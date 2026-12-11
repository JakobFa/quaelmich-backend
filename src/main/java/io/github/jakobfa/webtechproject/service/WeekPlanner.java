package io.github.jakobfa.webtechproject.service;

import static io.github.jakobfa.webtechproject.service.PlanPhases.isLoadPhase;
import static io.github.jakobfa.webtechproject.service.RollingWindowFit.easyTssPerMinute;
import static io.github.jakobfa.webtechproject.service.RollingWindowFit.fitRollingTss;
import static io.github.jakobfa.webtechproject.service.RollingWindowFit.fitRollingWindow;
import static io.github.jakobfa.webtechproject.service.RollingWindowFit.windowMinutes;
import static io.github.jakobfa.webtechproject.service.RollingWindowFit.windowTss;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.WeeklyAvailability;
import io.github.jakobfa.webtechproject.model.Workout;
import io.github.jakobfa.webtechproject.model.WorkoutType;
import io.github.jakobfa.webtechproject.service.EventProfile.Focus;
import io.github.jakobfa.webtechproject.service.RiddenLoad.RollingCap;

/**
 * Setzt eine einzelne Woche zusammen: Ruhetag, lange Ausfahrt, harte Einheiten auf passende Tage, lockere Tage,
 * Auffüllen, Erholungs- und Event-Woche. Was in die Woche soll, gibt {@link WeekPlan} vor. Teil von
 * {@link PlanGenerator}.
 */
final class WeekPlanner {

	private final WorkoutLibrary library;

	WeekPlanner(WorkoutLibrary library) {
		this.library = library;
	}

	/** Die lange Ausfahrt und ihr Partner am Back-to-back-Wochenende (Anteil der langen Ausfahrt) */
	static final double BACK_TO_BACK_PARTNER_SHARE = 0.8;
	/** Alle anderen lockeren Tage sind kürzer als die lange Ausfahrt – es gibt höchstens zwei lange Tage */
	static final double OTHER_DAYS_SHARE = 0.6;
	/** Beide Tage eines Back-to-back müssen mindestens so lang sein können, sonst lohnt es sich nicht */
	static final int MIN_BACK_TO_BACK_MINUTES = 180;

	/** In Erholungswochen zählt eine Fahrt ab so vielen Minuten als Grundlage (Zone 2) statt als Ausrollen */
	static final int RECOVERY_ENDURANCE_MIN_MINUTES = 45;

	/** Beim Kürzen für den Wochendeckel werden lockere Fahrten nicht kürzer als das */
	static final int MIN_CAPPED_RIDE = 45;

	/** Kurze Alternativen (je ≤ 1 h), wenn die geplante harte Einheit an keinem Tag Platz hat */
	private static final List<WorkoutType> SHORT_FALLBACKS = List.of(WorkoutType.TEMPO, WorkoutType.VO2MAX);

	/** Höchstens so viele lockere Fahrten pro Woche, die die Grenzen auf das Minimum gekürzt haben */
	static final int MAX_MINIMUM_RIDES = 2;

	/** Was in einer normalen Woche geplant wird */
	record WeekPlan(Phase phase, int weekIndex, int step, double volume, int longRideMinutes,
			boolean tempoLongRide, List<WorkoutType> hardWorkouts, RollingCap rolling, boolean backToBack,
			java.util.Set<LocalDate> doneHardDays, EventProfile.Focus focus, java.util.Set<LocalDate> ftpTestDays,
			boolean specialties) {
	}

	boolean isHardWorkout(PlannedWorkout planned) {
		return !Set.of(WorkoutType.RECOVERY, WorkoutType.ENDURANCE, WorkoutType.LONG_RIDE)
				.contains(library.resolve(planned.getWorkoutId(), planned.getDurationMinutes()).orElseThrow().getType());
	}

	/**
	 * Hat eine Woche an allen sieben Tagen Zeit, bleibt ein Tag frei: der mit der knappsten Zeit, bei Gleichstand
	 * der, der der Wochenmitte am nächsten liegt (so grenzt er nicht an die lange Ausfahrt am Wochenende).
	 */
	static List<LocalDate> withRestDay(List<LocalDate> days, WeeklyAvailability availability) {
		return withRestDay(days, availability, 0, java.util.Set.of());
	}

	/**
	 * Wie oben; trainedBefore = so viele Tage der Woche (vor den hier geplanten) waren schon Trainingstage, avoid =
	 * Tage mit feststehender Einheit (selbst gewählt, abgehakt): Sie werden nicht zum Ruhetag.
	 */
	static List<LocalDate> withRestDay(List<LocalDate> days, WeeklyAvailability availability, int trainedBefore,
			java.util.Set<LocalDate> avoid) {
		if (days.size() + trainedBefore < 7) {
			return days;
		}
		List<LocalDate> candidates = days.stream().filter(day -> !avoid.contains(day)).toList();
		if (candidates.isEmpty()) {
			return days;
		}
		LocalDate rest = candidates.stream()
				.min(Comparator.comparingInt((LocalDate day) -> availableMinutes(availability, day))
						.thenComparingInt(day -> Math.abs(day.getDayOfWeek().getValue() - DayOfWeek.WEDNESDAY.getValue())))
				.orElseThrow();
		return days.stream().filter(day -> !day.equals(rest)).toList();
	}

	// ---------- Wochen zusammensetzen ----------

	List<PlannedWorkout> planWeek(WeeklyAvailability availability, List<LocalDate> days, WeekPlan plan) {
		if (days.isEmpty()) {
			return List.of();
		}

		// Tag mit der meisten Zeit wird die lange Ausfahrt (bei Gleichstand der spätere, meist Wochenende)
		LocalDate longDay = days.stream()
				.max(Comparator.comparingInt((LocalDate day) -> availableMinutes(availability, day))
						.thenComparing(Comparator.naturalOrder()))
				.orElseThrow();

		// Back-to-back: der Tag davor wird die lange Ausfahrt, der mit der meisten Zeit ihr kürzerer Partner
		LocalDate partnerDay = null;
		if (plan.backToBack()) {
			LocalDate before = longDay.minusDays(1);
			if (days.contains(before) && availableMinutes(availability, before) >= MIN_BACK_TO_BACK_MINUTES
					&& availableMinutes(availability, longDay) >= MIN_BACK_TO_BACK_MINUTES) {
				partnerDay = longDay;
				longDay = before;
			}
		}
		LocalDate firstLong = longDay;
		LocalDate lastLong = partnerDay != null ? partnerDay : longDay;
		LocalDate partner = partnerDay;

		// Harte Einheiten nicht am Tag der langen Ausfahrt (bzw. des Back-to-back) und nicht direkt davor oder
		// danach. Sie sind kurz und kommen deshalb auf den Tag mit der knappsten Zeit, auf den sie noch passen –
		// die Tage mit viel Zeit bleiben für Umfang (Grundlage, lange Ausfahrt). Bei gleicher Zeit gilt der frühere.
		// Der Tag nach einem großen Umfangstag (meist der Montag nach dem Wochenende) kommt nur zum Zug, wenn sonst
		// nichts passt – mit müden Beinen leidet die Qualität der Intervalle.
		List<LocalDate> candidates = days.stream()
				.filter(day -> day.isBefore(firstLong.minusDays(1)) || day.isAfter(lastLong.plusDays(1)))
				.sorted(Comparator.comparing((LocalDate day) -> isAfterBigDay(availability, day))
						.thenComparingInt(day -> availableMinutes(availability, day)))
				.toList();

		List<PlannedWorkout> week = new ArrayList<>();
		// schon gefahrene harte Tage dieser Woche: sie belegen ihren Tag, der Tag danach bleibt locker
		List<LocalDate> hardDays = new ArrayList<>(plan.doneHardDays());
		// Tage, die frei bleiben: vor dem FTP-Test braucht es einen Pausentag, sonst misst er Müdigkeit statt FTP
		java.util.Set<LocalDate> restDays = new java.util.HashSet<>();
		// Ein schon feststehender FTP-Test (selbst gewählt): der Tag davor bleibt frei – es sei denn, es ist die lange
		// Ausfahrt (die bleibt)
		for (LocalDate testDay : plan.ftpTestDays()) {
			if (!testDay.minusDays(1).equals(firstLong)) {
				restDays.add(testDay.minusDays(1));
			}
		}
		// Erholungswoche mit vielen Trainingstagen: der Tag nach dem großen Umfangstag (meist der Montag nach dem
		// Belastungs-Wochenende) bleibt ganz frei – statt jeden Tag dieselbe kurze Grundlage
		if (plan.phase() == Phase.RECOVERY && days.size() >= RECOVERY_REST_MIN_DAYS) {
			days.stream().filter(day -> !day.equals(firstLong) && !day.equals(partner))
					.filter(day -> isAfterBigDay(availability, day)).findFirst().ifPresent(restDays::add);
		}

		// Abwechslung: je Trainingsart jede Woche das nächste Workout derselben Stufe (zweimal dieselbe Art in
		// einer Woche: zwei verschiedene)
		int weekOfYear = days.getFirst().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
		java.util.Map<WorkoutType, Integer> sameTypeThisWeek = new java.util.EnumMap<>(WorkoutType.class);
		for (WorkoutType type : plan.hardWorkouts()) {
			int rotation = weekOfYear + sameTypeThisWeek.merge(type, 1, Integer::sum) - 1;
			// passt die geplante Stufe nicht in die Zeit, wird es die nächstleichtere Variante –
			// und passt gar keine, eine kürzere Trainingsart, damit kurze Tage nicht ohne Reiz bleiben
			List<Workout> options = new ArrayList<>();
			// Spezialeinheiten für dieses Ziel (z. B. Kraftausdauer für Ultra) kommen reihum zuerst an die Reihe
			if (plan.specialties() && Math.floorMod(rotation + type.ordinal(), SPECIALTY_EVERY_NTH_WEEK) == 0) {
				options.addAll(rotated(library.specialtiesFor(type, plan.step(), plan.focus()), rotation));
			}
			// in Erholungswochen immer die kleinste Stufe
			for (int step = plan.phase() == Phase.RECOVERY ? 0 : plan.step(); step >= 0; step--) {
				options.addAll(rotated(library.alternatives(type, step, plan.focus()), rotation));
			}
			// passt nicht mal der FTP-Test, gibt es stattdessen eine normale kurze Einheit
			SHORT_FALLBACKS.stream().filter(fallback -> fallback != type)
					.forEach(fallback -> options.add(library.variant(fallback, 0)));
			for (Workout workout : options) {
				// der Test braucht gut eine Stunde: notfalls auch direkt neben der langen Ausfahrt –
				// nicht ideal frisch, aber besser als gar kein Test
				boolean ftpTest = workout.getType() == WorkoutType.FTP_TEST;
				List<LocalDate> possibleDays = ftpTest
						? java.util.stream.Stream.concat(candidates.stream(),
								days.stream().filter(day -> !day.equals(firstLong) && !day.equals(partner)
										&& !candidates.contains(day)))
								.filter(candidate -> hasRestDayBefore(candidate, days, availability, firstLong, partner))
								// zuerst Tage, an denen der Vortag ohnehin frei ist
								.sorted(Comparator.comparing((LocalDate candidate) -> days.contains(candidate.minusDays(1))))
								.toList()
						: candidates;
				var day = possibleDays.stream()
						.filter(candidate -> !hardDays.contains(candidate) && !restDays.contains(candidate))
						.filter(candidate -> hardDays.stream()
								.noneMatch(hard -> Math.abs(ChronoUnit.DAYS.between(hard, candidate)) == 1))
						.filter(candidate -> fitsInto(workout, availableMinutes(availability, candidate)))
						.findFirst();
				if (day.isPresent()) {
					hardDays.add(day.get());
					if (ftpTest) {
						restDays.add(day.get().minusDays(1)); // der Tag davor bleibt frei (falls er ein Trainingstag wäre)
					}
					int available = availableMinutes(availability, day.get());
					// etwas zu lang: Aufwärmen und Ausfahren kürzen statt eine leichtere Stufe zu nehmen
					Integer length = workout.getDurationInMinutes() > available ? available : null;
					week.add(new PlannedWorkout(day.get(), workout, length, plan.phase()));
					break;
				}
			}
		}

		// Minuten der lockeren Tage und der langen Ausfahrt erst festlegen, dann für den Wochendeckel kürzen
		java.util.Map<LocalDate, Integer> flexible = new java.util.TreeMap<>();
		for (LocalDate day : days) {
			if (hardDays.contains(day) || restDays.contains(day)) {
				continue;
			}
			int available = availableMinutes(availability, day);
			if (day.equals(longDay)) {
				// Erholung und Tapering: auch kürzer als das, was am Wochenende sonst möglich ist –
				// sonst wäre die lange Ausfahrt bei knapper Zeit genauso lang wie in normalen Wochen
				int possible = (int) (available * switch (plan.phase()) {
					case RECOVERY -> 0.75;
					case TAPER -> 0.6;
					default -> 1.0;
				});
				flexible.put(day, Math.min(plan.longRideMinutes(), possible));
			} else if (day.equals(partner)) {
				// zweiter langer Tag: kürzer als der erste, damit die Ermüdung tragbar bleibt
				flexible.put(day, floorToQuarterHour(Math.min(available * plan.volume(),
						flexible.get(firstLong) * BACK_TO_BACK_PARTNER_SHARE)));
			} else {
				// alle anderen lockeren Tage deutlich kürzer als die lange Ausfahrt: höchstens zwei lange Tage
				flexible.put(day, floorToQuarterHour(Math.min(available * plan.volume(),
						Math.max(MIN_CAPPED_RIDE, plan.longRideMinutes() * OTHER_DAYS_SHARE))));
			}
		}
		if (plan.rolling() != null) {
			java.util.Map<LocalDate, Integer> beforeCaps = new java.util.HashMap<>(flexible);
			java.util.Map<LocalDate, Integer> hardByDay = new java.util.HashMap<>();
			for (PlannedWorkout hard : week) {
				hardByDay.merge(hard.getDate(), library.resolve(hard.getWorkoutId(), hard.getDurationMinutes())
						.orElseThrow().getDurationInMinutes(), Integer::sum);
			}
			fitRollingWindow(flexible, longDay, hardByDay, plan.rolling().daily(), plan.rolling().fixed(),
					plan.rolling().weeklyCapMinutes());
			if (plan.rolling().weeklyCapTss() < Integer.MAX_VALUE) {
				java.util.Map<LocalDate, Integer> hardTss = new java.util.HashMap<>();
				for (PlannedWorkout hard : week) {
					hardTss.merge(hard.getDate(), library.resolve(hard.getWorkoutId(), hard.getDurationMinutes())
							.orElseThrow().getTss(), Integer::sum);
				}
				fitRollingTss(flexible, longDay, hardTss, plan.rolling().dailyTss(), plan.rolling().fixed(),
						plan.rolling().weeklyCapTss());
			}
			List<LocalDate> dropped = new ArrayList<>();
			// Haben die Grenzen viele lockere Tage auf das Minimum gekürzt, bleiben nur zwei davon – lieber weniger
			// Fahrten als jeden Tag dieselbe kurze Grundlage. Zuerst fallen Tage nach einem großen Umfangstag weg,
			// dann die späteren.
			List<LocalDate> cutToMinimum = flexible.keySet().stream()
					.filter(day -> !day.equals(firstLong) && !day.equals(partner))
					.filter(day -> flexible.get(day) <= MIN_CAPPED_RIDE && beforeCaps.getOrDefault(day, 0) > MIN_CAPPED_RIDE)
					.sorted(Comparator.comparing((LocalDate day) -> !isAfterBigDay(availability, day))
							.thenComparing(Comparator.reverseOrder()))
					.toList();
			for (int i = 0; i < cutToMinimum.size() - MAX_MINIMUM_RIDES; i++) {
				dropped.add(cutToMinimum.get(i));
			}
			// Die Minuten gehen nicht verloren: Sie kommen auf die übrigen lockeren Tage, soweit dort Zeit ist (sonst
			// sänke der Umfang Woche für Woche, weil die nächste Obergrenze aus dem Gefahrenen folgt)
			int freed = 0;
			for (LocalDate day : dropped) {
				freed += flexible.remove(day);
			}
			List<LocalDate> receivers = flexible.keySet().stream()
					.sorted(Comparator.comparingInt((LocalDate day) -> flexible.get(day) - availableMinutes(availability, day)))
					.toList();
			for (LocalDate day : receivers) {
				int room = Math.min(availableMinutes(availability, day), beforeCaps.getOrDefault(day, Integer.MAX_VALUE))
						- flexible.get(day);
				int add = floorToQuarterHour(Math.min(Math.max(0, room), freed));
				if (add > 0) {
					flexible.merge(day, add, Integer::sum);
					freed -= add;
				}
			}
		}
		fillHardDays(week, availability, plan, flexible, days.getLast());

		// ein lockerer Tag pro Woche bekommt Einlagen (Antritte oder Tempo), damit nicht jeder Tag gleich aussieht –
		// in der Erholungswoche ohne kurze Qualitätseinheit ein paar Antritte, die die Beine wach halten
		boolean recoverySpice = plan.phase() == Phase.RECOVERY && plan.hardWorkouts().isEmpty();
		boolean spiceWeek = plan.phase() == Phase.BASE || plan.phase() == Phase.BUILD || plan.phase() == Phase.PEAK
				|| recoverySpice;
		boolean spiced = false;
		for (var entry : flexible.entrySet()) {
			LocalDate day = entry.getKey();
			int minutes = entry.getValue();
			if (day.equals(longDay)) {
				// Wochenend-Fahrer: passt keine harte Einheit in die Woche, bekommt die lange Ausfahrt im Aufbau und in
				// der Spitze Tempo-Blöcke – sonst gäbe es über Wochen keinen Reiz oberhalb der Grundlage
				boolean noQuality = hardDays.isEmpty() && !plan.hardWorkouts().isEmpty()
						&& (plan.phase() == Phase.BUILD || plan.phase() == Phase.PEAK);
				week.add(longRide(day, minutes, plan, noQuality));
			} else {
				int available = availableMinutes(availability, day);
				PlannedWorkout easy = easyWorkout(day, minutes, available, plan.phase());
				// der Tag nach einem FTP-Test bleibt ohne Einlagen (der Test ermüdet)
				boolean afterTest = plan.ftpTestDays().contains(day.minusDays(1))
						|| week.stream().anyMatch(planned -> planned.getWorkoutId() != null
								&& planned.getWorkoutId() == WorkoutLibrary.FTP_TEST
								&& planned.getDate().equals(day.minusDays(1)));
				if (spiceWeek && !spiced && !afterTest && !isAfterBigDay(availability, day)
						&& easy.getWorkoutId() == WorkoutLibrary.endurance(60).getId()) {
					int length = easy.getDurationMinutes();
					// reihum: Antritte, Tempo-Einlagen, Tempo-Finale (Abwechslung unter der Woche)
					Workout spice = recoverySpice ? WorkoutLibrary.enduranceWithSprints(length)
							: switch (plan.weekIndex() % 3) {
						case 0 -> WorkoutLibrary.enduranceWithSprints(length);
						case 1 -> WorkoutLibrary.enduranceWithTempo(length);
						default -> WorkoutLibrary.enduranceWithFinish(length);
					};
					easy = new PlannedWorkout(day, spice, length, plan.phase());
					spiced = true;
				}
				week.add(easy);
			}
		}

		week.sort(Comparator.comparing(PlannedWorkout::getDate));
		return week;
	}

	/** Ab so vielen Trainingstagen bekommt eine Erholungswoche einen zusätzlichen freien Tag */
	static final int RECOVERY_REST_MIN_DAYS = 5;

	/** Erst ab so viel Zusatzzeit lohnt sich das Auffüllen eines harten Tags */
	static final int FILL_MIN_EXTRA = 15;
	/** Ab so viel verfügbarer Zeit gilt ein Tag als großer Umfangstag (lange Ausfahrt, lange Grundlage) */
	static final int BIG_DAY_MINUTES = 180;

	/** Ist der Vortag (laut Wochenzeit) ein großer Umfangstag? Gilt auch über die Wochengrenze (So → Mo). */
	static boolean isAfterBigDay(WeeklyAvailability availability, LocalDate day) {
		return availableMinutes(availability, day.minusDays(1)) >= BIG_DAY_MINUTES;
	}

	/**
	 * Wie lang die harte Einheit mit lockerer Grundlage nach dem Hauptteil werden soll (siehe WorkoutFitter):
	 * aerober Umfang, der kaum zusätzlich ermüdet. Im gleichen Verhältnis wie die lockeren Tage (Umfangsfaktor),
	 * nicht in Erholung und Tapering. null = Workout bleibt, wie es ist.
	 */
	static Integer filledLength(Workout workout, int available, WeekPlan plan) {
		if (!isLoadPhase(plan.phase()) || !WorkoutLibrary.isLengthAdjustable(workout)) {
			return null;
		}
		int target = Math.min(available, floorToQuarterHour(available * plan.volume()));
		return target >= workout.getDurationInMinutes() + FILL_MIN_EXTRA ? target : null;
	}

	/**
	 * Füllt die harten Tage auf (siehe filledLength) – erst wenn die lockeren Tage feststehen und nur so weit, wie
	 * jedes 7-Tage-Fenster unter dem Deckel bleibt. Eine harte Einheit wird dabei nie länger als die längste lockere
	 * Fahrt der Woche.
	 */
	private void fillHardDays(List<PlannedWorkout> week, WeeklyAvailability availability, WeekPlan plan,
			java.util.Map<LocalDate, Integer> flexible, LocalDate lastDay) {
		int longest = flexible.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		for (int i = 0; i < week.size(); i++) {
			PlannedWorkout hard = week.get(i);
			if (hard.getWorkoutId() == null || hard.getWorkoutId() >= WorkoutLibrary.CUSTOM_ID_OFFSET) {
				continue;
			}
			Workout workout = library.findById(hard.getWorkoutId()).orElseThrow();
			int current = library.resolve(hard.getWorkoutId(), hard.getDurationMinutes()).orElseThrow()
					.getDurationInMinutes();
			Integer target = filledLength(workout, availableMinutes(availability, hard.getDate()), plan);
			if (target == null) {
				continue;
			}
			int length = Math.min(target, longest);
			if (plan.rolling() != null) {
				java.util.Map<LocalDate, Integer> hardByDay = new java.util.HashMap<>();
				for (PlannedWorkout other : week) {
					hardByDay.merge(other.getDate(), library.resolve(other.getWorkoutId(), other.getDurationMinutes())
							.orElseThrow().getDurationInMinutes(), Integer::sum);
				}
				int slack = Integer.MAX_VALUE;
				for (LocalDate end = hard.getDate(); !end.isAfter(lastDay); end = end.plusDays(1)) {
					slack = Math.min(slack, plan.rolling().weeklyCapMinutes() - windowMinutes(end, flexible, hardByDay,
							plan.rolling().daily(), plan.rolling().fixed()));
				}
				if (plan.rolling().weeklyCapTss() < Integer.MAX_VALUE) {
					// das Auffüllen ist lockere Grundlage: so viele Minuten, wie die Belastung noch zulässt
					java.util.Map<LocalDate, Integer> hardTss = new java.util.HashMap<>();
					for (PlannedWorkout other : week) {
						hardTss.merge(other.getDate(), library.resolve(other.getWorkoutId(), other.getDurationMinutes())
								.orElseThrow().getTss(), Integer::sum);
					}
					for (LocalDate end = hard.getDate(); !end.isAfter(lastDay); end = end.plusDays(1)) {
						int tssSlack = plan.rolling().weeklyCapTss() - windowTss(end, flexible, hardTss,
								plan.rolling().dailyTss(), plan.rolling().fixed());
						slack = Math.min(slack, (int) (tssSlack / easyTssPerMinute()));
					}
				}
				length = Math.min(length, current + Math.max(0, slack));
			}
			length = floorToQuarterHour(length);
			if (length >= current + FILL_MIN_EXTRA) {
				week.set(i, new PlannedWorkout(hard.getDate(), workout, length, plan.phase()));
			}
		}
	}

	/** Passt das Workout in die Zeit – notfalls mit gekürztem Rahmen (die Intervalle bleiben gleich)? */
	/**
	 * Hat der Tag vor dem FTP-Test Pause? Entweder ist er ohnehin frei (kein Trainingstag, auch am Wochenwechsel: dann
	 * darf er keine Zeit haben), oder er lässt sich freihalten – nur die lange Ausfahrt (und ihr Partner) bleibt.
	 */
	private static boolean hasRestDayBefore(LocalDate candidate, List<LocalDate> days, WeeklyAvailability availability,
			LocalDate longDay, LocalDate partner) {
		LocalDate before = candidate.minusDays(1);
		if (!days.contains(before)) {
			// am Wochenbeginn kennen wir die Woche davor nicht: frei nur, wenn der Vortag keine Zeit hat
			return !before.getDayOfWeek().equals(DayOfWeek.SUNDAY) || availableMinutes(availability, before) == 0;
		}
		return !before.equals(longDay) && !before.equals(partner);
	}

	private static boolean fitsInto(Workout workout, int availableMinutes) {
		return workout.getDurationInMinutes() <= availableMinutes
				|| (WorkoutLibrary.isLengthAdjustable(workout) && WorkoutFitter.minimumMinutes(workout) <= availableMinutes);
	}

	/** Dieselben Workouts, beginnend bei Nummer offset (reihum) */
	private static List<Workout> rotated(List<Workout> workouts, int offset) {
		if (workouts.isEmpty()) {
			return workouts;
		}
		List<Workout> result = new ArrayList<>(workouts);
		java.util.Collections.rotate(result, -Math.floorMod(offset, workouts.size()));
		return result;
	}

	private PlannedWorkout longRide(LocalDate day, int targetMinutes, WeekPlan plan, boolean forceTempo) {
		int minutes = floorToQuarterHour(targetMinutes);
		if (minutes < 150) {
			return easyWorkout(day, minutes, targetMinutes, plan.phase());
		}
		if ((plan.tempoLongRide() || forceTempo) && plan.phase() != Phase.RECOVERY
				&& minutes >= (forceTempo ? 150 : 180)) {
			return new PlannedWorkout(day, WorkoutLibrary.longRideWithTempo(minutes), minutes, plan.phase());
		}
		// Ultra und lange Events: jede zweite lange Ausfahrt (ohne Tempo-Blöcke) wird in der letzten Stunde
		// progressiv schneller – Ermüdungsresistenz, ohne hart zu sein
		boolean longEvent = plan.focus() == EventProfile.Focus.ULTRA || plan.focus() == EventProfile.Focus.LONG_FLAT
				|| plan.focus() == EventProfile.Focus.LONG_CLIMBING;
		if (longEvent && minutes >= PROGRESSIVE_LONG_RIDE_MIN_MINUTES && plan.weekIndex() % 2 == 1
				&& (plan.phase() == Phase.BASE || plan.phase() == Phase.BUILD)) {
			return new PlannedWorkout(day, WorkoutLibrary.longRideProgressive(minutes), minutes, plan.phase());
		}
		return new PlannedWorkout(day, WorkoutLibrary.longRide(minutes), minutes, plan.phase());
	}

	/** Jede so-vielte Woche stellt der Plan eine passende Spezialeinheit vor die normale Auswahl */
	static final int SPECIALTY_EVERY_NTH_WEEK = 3;

	/** Eine progressive lange Ausfahrt braucht mindestens so viel Zeit (eine Stunde Steigerung plus Rahmen) */
	static final int PROGRESSIVE_LONG_RIDE_MIN_MINUTES = 210;

	/** So viele Belastungswochen vor einer Erholungswoche dienen als Vergleich */
	static final int RECOVERY_REFERENCE_WEEKS = 3;

	/**
	 * Eine Erholungswoche soll leichter sein als die Wochen davor. Die kurze Qualitätseinheit und Grundlage statt
	 * Ausrollen schon ab 45 min sollen sie nicht zu stark abfallen lassen – bei wenig Zeit sind die Belastungswochen
	 * aber schon auf kurzes Ausrollen gekürzt, und dann wäre die Erholungswoche schwerer. Liegt sie über der Grenze
	 * (die Belastung der Wochen davor mal recoveryAcuteRatio, und die Obergrenze aus dem Gefahrenen, wo bekannt),
	 * werden erst die kurzen lockeren Fahrten wieder Ausrollen, dann fällt auch die Qualitätseinheit weg.
	 */
	List<PlannedWorkout> withinRecoveryLimit(List<PlannedWorkout> planned, List<PlannedWorkout> plan,
			PlanHistory history, LocalDate monday, WeekPlan week, WeeklyAvailability availability,
			List<LocalDate> trainingDays) {
		double limit = week.rolling() == null ? Integer.MAX_VALUE : week.rolling().weeklyCapTss();
		// Vergleich: was in den Belastungswochen davor geplant war – für vergangene Wochen der damalige Plan
		List<Integer> loads = new ArrayList<>();
		for (int back = 1; back <= RECOVERY_REFERENCE_WEEKS; back++) {
			LocalDate start = monday.minusWeeks(back);
			PlanHistory.Week past = history.weeks().get(start);
			if (past != null && past.plannedTss() > 0) {
				if (!history.recoveryDays().contains(start)) {
					loads.add(past.plannedTss());
				}
				continue;
			}
			List<PlannedWorkout> generated = plan.stream().filter(p -> !p.getDate().isBefore(start)
					&& p.getDate().isBefore(start.plusWeeks(1))).toList();
			if (!generated.isEmpty() && isLoadPhase(generated.getFirst().getPhase())) {
				loads.add(tssOf(generated));
			}
		}
		java.util.OptionalDouble before = loads.stream().mapToInt(Integer::intValue).average();
		if (before.isPresent()) {
			limit = Math.min(limit, before.getAsDouble() * p().recoveryAcuteRatio());
		}
		if (tssOf(planned) <= limit) {
			return planned;
		}
		List<PlannedWorkout> lighter = withoutRepeats(shortRidesAsRecovery(planned));
		if (tssOf(lighter) <= limit) {
			return lighter;
		}
		if (!week.hardWorkouts().isEmpty()) {
			WeekPlan withoutTouch = new WeekPlan(week.phase(), week.weekIndex(), week.step(), week.volume(),
					week.longRideMinutes(), week.tempoLongRide(), List.of(), week.rolling(), week.backToBack(),
					week.doneHardDays(), week.focus(), week.ftpTestDays(), week.specialties());
			lighter = withoutRepeats(shortRidesAsRecovery(planWeek(availability, trainingDays, withoutTouch)));
			if (tssOf(lighter) <= limit) {
				return lighter;
			}
		}
		// sind die Belastungswochen selbst nur kurzes Ausrollen: dann wenigstens kürzer
		return withoutRepeats(lighter.stream().map(ride -> {
			Workout workout = library.resolve(ride.getWorkoutId(), ride.getDurationMinutes()).orElseThrow();
			return workout.getType() == WorkoutType.RECOVERY && workout.getDurationInMinutes() > MIN_RECOVERY_RIDE
					? new PlannedWorkout(ride.getDate(), WorkoutLibrary.recovery(MIN_RECOVERY_RIDE),
							MIN_RECOVERY_RIDE, ride.getPhase())
					: ride;
		}).toList());
	}

	/** Kürzeste Ausrollfahrt (wie in easyWorkout) */
	static final int MIN_RECOVERY_RIDE = 30;
	/** Höchstens so oft dieselbe lockere Fahrt in einer Erholungswoche, sonst lieber ein freier Tag mehr */
	static final int MAX_SAME_EASY_RIDES = 3;

	/** Dieselbe Ausrollfahrt öfter als MAX_SAME_EASY_RIDES: die späteren fallen weg (Erholung: ein Tag frei mehr) */
	private List<PlannedWorkout> withoutRepeats(List<PlannedWorkout> week) {
		Map<String, Integer> seen = new java.util.HashMap<>();
		return week.stream().filter(ride -> {
			Workout workout = library.resolve(ride.getWorkoutId(), ride.getDurationMinutes()).orElseThrow();
			return workout.getType() != WorkoutType.RECOVERY
					|| seen.merge(workout.getTitle(), 1, Integer::sum) <= MAX_SAME_EASY_RIDES;
		}).toList();
	}

	/** Lockere Fahrten unter einer Stunde (auch mit Antritten) werden Ausrollen, wie in Belastungswochen */
	private List<PlannedWorkout> shortRidesAsRecovery(List<PlannedWorkout> week) {
		return week.stream().map(planned -> {
			Workout workout = library.resolve(planned.getWorkoutId(), planned.getDurationMinutes()).orElseThrow();
			if (workout.getType() != WorkoutType.ENDURANCE || workout.getDurationInMinutes() >= 60) {
				return planned;
			}
			int minutes = workout.getDurationInMinutes();
			return new PlannedWorkout(planned.getDate(), WorkoutLibrary.recovery(minutes), minutes,
					planned.getPhase());
		}).toList();
	}

	private int tssOf(List<PlannedWorkout> week) {
		return week.stream().mapToInt(planned -> library.resolve(planned.getWorkoutId(), planned.getDurationMinutes())
				.orElseThrow().getTss()).sum();
	}

	/** Grundlage ab einer Stunde, sonst lockeres Ausrollen (mindestens 30 min, nie mehr als verfügbar) */
	private PlannedWorkout easyWorkout(LocalDate day, int minutes, int available, Phase phase) {
		// Erholungswoche: schon ab 45 min Grundlage statt Ausrollen – sonst fällt die Belastung (TSS) um über 70 %,
		// gewünscht sind etwa 30 bis 50 %; weniger Umfang, aber nicht nur Regenerationstempo
		if (minutes >= (phase == Phase.RECOVERY ? RECOVERY_ENDURANCE_MIN_MINUTES : 60)) {
			int capped = Math.min(minutes, 300);
			return new PlannedWorkout(day, WorkoutLibrary.endurance(capped), capped, phase);
		}
		int atLeast = Math.min(Math.max(minutes, 30), available);
		return new PlannedWorkout(day, WorkoutLibrary.recovery(atLeast), atLeast, phase);
	}

	/**
	 * Event-Woche: früh in der Woche eine kurze, knackige Einheit, sonst locker und kurz.
	 * Zwei Tage vor dem Event Ruhe, am Vortag ein kurzer Opener.
	 */
	List<PlannedWorkout> planEventWeek(WeeklyAvailability availability, List<LocalDate> days, LocalDate eventDate,
			EventProfile profile) {
		List<PlannedWorkout> week = new ArrayList<>();
		LocalDate dayBefore = eventDate.minusDays(1);
		LocalDate restDay = eventDate.minusDays(2);
		Workout sharpener = library.variant(
				profile.focus() == Focus.SHORT_INTENSE || profile.focus() == Focus.MIXED ? WorkoutType.VO2MAX
						: WorkoutType.THRESHOLD,
				0);
		Workout opener = library.findById(28L).orElseThrow();

		// die knackige Einheit mit Abstand zum Event (spätestens 3 Tage vorher), möglichst nicht am Tag nach einem
		// großen Umfangstag
		LocalDate sharpenerDay = days.stream()
				.filter(day -> day.isBefore(eventDate.minusDays(2))
						&& availableMinutes(availability, day) >= sharpener.getDurationInMinutes())
				.min(Comparator.comparing((LocalDate day) -> isAfterBigDay(availability, day))
						.thenComparing(Comparator.naturalOrder()))
				.orElse(null);
		for (LocalDate day : days) {
			int available = availableMinutes(availability, day);
			if (day.equals(restDay)) {
				continue;
			}
			if (day.equals(dayBefore)) {
				if (available >= opener.getDurationInMinutes()) {
					week.add(new PlannedWorkout(day, opener, null, Phase.TAPER));
				}
				continue;
			}
			if (day.equals(sharpenerDay)) {
				week.add(new PlannedWorkout(day, sharpener, null, Phase.TAPER));
				continue;
			}
			week.add(easyWorkout(day, Math.min(60, floorToQuarterHour(available * 0.4)), available, Phase.TAPER));
		}
		return week;
	}

	static int availableMinutes(WeeklyAvailability availability, LocalDate day) {
		return (int) Math.round(availability.hoursOn(day.getDayOfWeek()) * 60);
	}

	/** Abrunden, damit nie mehr Zeit geplant wird, als verfügbar ist */
	static int floorToQuarterHour(double minutes) {
		return (int) (Math.floor(minutes / 15) * 15);
	}

	/** Die Stellschrauben für diesen Lauf (in der App immer PlanParameters.DEFAULT) */
	private static PlanParameters p() {
		return PlanParameters.current();
	}
}
