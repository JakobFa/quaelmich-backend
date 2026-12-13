package io.github.jakobfa.webtechproject.service;

import static io.github.jakobfa.webtechproject.service.PlanPhases.FTP_TEST_EVERY_WEEKS;
import static io.github.jakobfa.webtechproject.service.PlanPhases.adaptPhase;
import static io.github.jakobfa.webtechproject.service.PlanPhases.followPastWeek;
import static io.github.jakobfa.webtechproject.service.PlanPhases.isFtpTestWeek;
import static io.github.jakobfa.webtechproject.service.PlanPhases.isLoadPhase;
import static io.github.jakobfa.webtechproject.service.PlanPhases.labelsFor;
import static io.github.jakobfa.webtechproject.service.PlanPhases.openLabels;
import static io.github.jakobfa.webtechproject.service.PlanPhases.openPhases;
import static io.github.jakobfa.webtechproject.service.PlanPhases.phasesFor;
import static io.github.jakobfa.webtechproject.service.PlanProgression.backToBack;
import static io.github.jakobfa.webtechproject.service.PlanProgression.hardWorkoutsFor;
import static io.github.jakobfa.webtechproject.service.PlanProgression.longRideMinutes;
import static io.github.jakobfa.webtechproject.service.PlanProgression.progressionStep;
import static io.github.jakobfa.webtechproject.service.PlanProgression.startVolume;
import static io.github.jakobfa.webtechproject.service.PlanProgression.useTempoLongRide;
import static io.github.jakobfa.webtechproject.service.PlanProgression.volumeFactor;
import static io.github.jakobfa.webtechproject.service.PlanProgression.withoutDoneHard;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.isPastVirtualWeek;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.memoryAllowed;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.rollingCap;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.rollingTssCap;
import static io.github.jakobfa.webtechproject.service.WeekPlanner.MIN_CAPPED_RIDE;
import static io.github.jakobfa.webtechproject.service.WeekPlanner.availableMinutes;
import static io.github.jakobfa.webtechproject.service.WeekPlanner.withRestDay;
import static java.time.temporal.TemporalAdjusters.previousOrSame;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.Event;
import io.github.jakobfa.webtechproject.model.Level;
import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.WeeklyAvailability;
import io.github.jakobfa.webtechproject.model.Workout;
import io.github.jakobfa.webtechproject.model.WorkoutType;
import io.github.jakobfa.webtechproject.service.RiddenLoad.RollingCap;
import io.github.jakobfa.webtechproject.service.WeekPlanner.WeekPlan;

/**
 * Erzeugt einen Trainingsplan vom Startdatum bis zum Event – angepasst an das Ziel.
 *
 * Regeln (angelehnt an gängige Trainingslehre, z. B. Friel, Coggan, Seiler):
 * - Phasen rückwärts vom Event: Tapering (Event-Woche + 1), Spitze (2–3 Wochen), Aufbau (ca. 40 % der
 *   übrigen Zeit), davor Grundlage. Nach 3 Belastungswochen folgt eine Erholungswoche – nie direkt vor der Spitze.
 * - Der Umfang steigt: Woche 1 nutzt ca. 70 % der verfügbaren Zeit, dann 5 % mehr pro Belastungswoche.
 * - Jede Woche mit Zeit an allen sieben Tagen bekommt einen Pausentag (der Tag mit der knappsten Zeit, bevorzugt
 *   mitten in der Woche).
 * - Der Umfang einer Belastungswoche steigt höchstens um 10 % gegenüber der Belastungswoche davor – auch wenn die
 *   eingetragene Zeit viel mehr hergäbe. Erholung und Tapering sind davon ausgenommen.
 * - Die lange Ausfahrt wächst aufs Ziel hin (bei langen Events von ca. 40 % auf 75 % der Event-Dauer, max. 6 h),
 *   bei langen Events im Aufbau mit Tempo-Blöcken im Renntempo.
 * - Die harten Workouts richten sich nach dem Schwerpunkt des Events (siehe {@link EventProfile})
 *   und nach der Wochenzeit: wenig Zeit → Sweet-Spot-betont, viel Zeit → polarisiert.
 * - Harte Einheiten nie an zwei Tagen hintereinander und nie direkt vor oder nach der langen Ausfahrt.
 * - FTP-Test am Anfang und zu Beginn des Aufbaus.
 * - Event-Woche: eine kurze, knackige Einheit, zwei Tage vorher Ruhe, am Vortag ein kurzer Opener.
 *
 * Hier liegt der Ablauf Woche für Woche. Die Regeln im Einzelnen stehen in eigenen Klassen:
 * {@link PlanPhases} (Phasen und Rhythmus), {@link PlanProgression} (Stufe, Umfang, harte Workouts),
 * {@link RiddenLoad} (Schnitte und Obergrenzen aus dem Gefahrenen), {@link WeekPlanner} (eine Woche zusammensetzen)
 * und {@link RollingWindowFit} (7-Tage-Fenster unter dem Deckel halten).
 */
@Component
public class PlanGenerator {

	static final int MAX_WEEKS = 52;

	/**
	 * Erhöhen, wenn sich die Regeln des Plans ändern: Bestehende Pläne werden sonst erst bei der nächsten neuen Fahrt
	 * neu gerechnet, weil der Abgleich nur auf neue Daten schaut.
	 */
	public static final int RULES_VERSION = 4;

	private final WorkoutLibrary library;
	private final WeekPlanner weekPlanner;

	public PlanGenerator(WorkoutLibrary library) {
		this.library = library;
		this.weekPlanner = new WeekPlanner(library);
	}

	public List<PlannedWorkout> generate(Athlete athlete, LocalDate startDate) {
		return generate(athlete, startDate, Map.of());
	}

	/** Nach einem Event: so viele Tage ohne harte Einheit (stattdessen locker ausrollen) */
	static final int RECOVERY_DAYS_AFTER_EVENT = 3;

	/**
	 * Saison mit mehreren gleich wichtigen Events: Abschnitt für Abschnitt auf das jeweils nächste hin –
	 * bis zum ersten wie immer, danach jeweils vom Tag nach dem Event an, mit ein paar lockeren Tagen zur
	 * Erholung. Ohne weitere Events genau derselbe Plan wie {@link #generate(Athlete, LocalDate, Map)}.
	 */
	public List<PlannedWorkout> generateSeason(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, List<Event> moreEvents) {
		return generateSeason(athlete, startDate, weekAvailability, moreEvents,
				startDate.plusWeeks(OPEN_HORIZON_WEEKS));
	}

	/**
	 * Wie oben; horizon = bis wann ein Plan ohne Event (Ziel ohne Termin) geplant wird. Bei Event-Zielen
	 * spielt er keine Rolle – dort endet der Plan mit dem Event.
	 */
	public List<PlannedWorkout> generateSeason(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, List<Event> moreEvents, LocalDate horizon) {
		return generateSeason(athlete, startDate, weekAvailability, moreEvents, horizon, PlanHistory.NONE);
	}

	/**
	 * Wie oben, aber der Plan richtet sich nach dem, was in den vergangenen Wochen wirklich gefahren wurde:
	 * Der Wochenumfang baut auf den gefahrenen Minuten auf, eine Erholungswoche entfällt nach einer zu schwach
	 * gefahrenen Belastungswoche, und nach längerer Krankheit gibt es einen lockeren Wiedereinstieg.
	 */
	public List<PlannedWorkout> generateSeason(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, List<Event> moreEvents, LocalDate horizon,
			PlanHistory history) {
		return athlete.hasEventGoal()
				? ridesOfSeason(athlete, startDate, weekAvailability, moreEvents, history)
				: generateOpenEnded(athlete, startDate, weekAvailability, horizon, history);
	}

	private List<PlannedWorkout> ridesOfSeason(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, List<Event> moreEvents, PlanHistory history) {
		if (moreEvents.isEmpty()) {
			return generate(athlete, startDate, weekAvailability, history);
		}
		List<Event> events = new ArrayList<>(moreEvents);
		events.add(athlete.getEvent());
		events.sort(Comparator.comparing(Event::getDate));

		List<PlannedWorkout> season = new ArrayList<>();
		LocalDate segmentStart = startDate;
		boolean afterEvent = false;
		for (Event event : events) {
			if (!event.getDate().isAfter(segmentStart)) {
				continue;
			}
			List<PlannedWorkout> segment = generate(withEvent(athlete, event), segmentStart, weekAvailability,
					history);
			if (afterEvent) {
				segment = recoverAfterEvent(segment, segmentStart);
			}
			season.addAll(segment);
			segmentStart = event.getDate().plusDays(1);
			afterEvent = true;
		}
		return season;
	}

	/** Gleicher Fahrer, anderes Ziel-Event (nur was der Generator braucht) */
	private static Athlete withEvent(Athlete athlete, Event event) {
		Athlete target = new Athlete();
		target.setLevel(athlete.getLevel());
		target.setAvailability(athlete.getAvailability());
		target.setFtp(athlete.getFtp());
		target.setEvent(event);
		return target;
	}

	/** Die ersten Tage nach einem Event: alles wird kurzes, lockeres Ausrollen (auch Grundlage und FTP-Test) */
	private List<PlannedWorkout> recoverAfterEvent(List<PlannedWorkout> segment, LocalDate firstDay) {
		LocalDate until = firstDay.plusDays(RECOVERY_DAYS_AFTER_EVENT - 1L);
		return segment.stream().map(planned -> {
			Workout workout = library.resolve(planned.getWorkoutId(), planned.getDurationMinutes()).orElseThrow();
			boolean shortRecovery = workout.getType() == WorkoutType.RECOVERY && workout.getDurationInMinutes() <= 45;
			if (planned.getDate().isAfter(until) || shortRecovery) {
				return planned;
			}
			int minutes = Math.max(30, Math.min(45, workout.getDurationInMinutes()));
			return new PlannedWorkout(planned.getDate(), WorkoutLibrary.recovery(minutes), minutes,
					planned.getPhase());
		}).toList();
	}

	/**
	 * Wie oben, aber mit abweichender Zeit für einzelne Wochen ("diese Woche habe ich weniger Zeit").
	 * Schlüssel ist der Montag der Woche.
	 */
	public List<PlannedWorkout> generate(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability) {
		return generate(athlete, startDate, weekAvailability, PlanHistory.NONE);
	}

	List<PlannedWorkout> generate(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, PlanHistory history) {
		LocalDate eventDate = athlete.getEvent().getDate();
		LocalDate firstMonday = startDate.with(previousOrSame(DayOfWeek.MONDAY));
		LocalDate eventMonday = eventDate.with(previousOrSame(DayOfWeek.MONDAY));
		int allWeeks = (int) ChronoUnit.WEEKS.between(firstMonday, eventMonday) + 1;
		if (allWeeks < 1) {
			return List.of();
		}
		List<Phase> phases = phasesFor(allWeeks);
		int loadWeeksTotal = (int) phases.stream().filter(PlanPhases::isLoadPhase).count();
		// Bei sehr weit entfernten Events nur das erste Jahr planen
		return planWeeks(athlete, EventProfile.of(athlete), phases, startDate, eventDate, weekAvailability,
				Math.min(allWeeks, MAX_WEEKS), loadWeeksTotal, history);
	}

	// ---------- Ziele ohne Event ----------

	/** Ein Plan ohne Event wird so weit im Voraus geplant (und beim Öffnen verlängert) */
	public static final int OPEN_HORIZON_WEEKS = 12;
	/** Nach so vielen Belastungswochen ist die lange Ausfahrt auf voller Länge */
	static final int OPEN_LOAD_WEEKS_TO_FULL = 12;

	/**
	 * Plan für ein Ziel ohne Termin (FTP, Ausdauer, fit bleiben, Berg): wiederkehrende 8-Wochen-Zyklen bis zum
	 * Horizont. FTP-Test zu Beginn und nach jedem Zyklus (direkt nach der Erholungswoche); die harten Einheiten
	 * werden von Zyklus zu Zyklus schwerer, bis zur Obergrenze des Levels.
	 */
	public List<PlannedWorkout> generateOpenEnded(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, LocalDate horizon) {
		return generateOpenEnded(athlete, startDate, weekAvailability, horizon, PlanHistory.NONE);
	}

	List<PlannedWorkout> generateOpenEnded(Athlete athlete, LocalDate startDate,
			Map<LocalDate, WeeklyAvailability> weekAvailability, LocalDate horizon, PlanHistory history) {
		LocalDate firstMonday = startDate.with(previousOrSame(DayOfWeek.MONDAY));
		int weeks = (int) ChronoUnit.WEEKS.between(firstMonday, horizon.with(previousOrSame(DayOfWeek.MONDAY)))
				+ 1;
		if (weeks < 1) {
			return List.of();
		}
		return planWeeks(athlete, EventProfile.of(athlete), openPhases(weeks), startDate, null, weekAvailability,
				weeks, OPEN_LOAD_WEEKS_TO_FULL, history);
	}

	/**
	 * Die Wochen nacheinander planen. eventDate null = Plan ohne Event: kein Tapering, keine Event-Woche,
	 * und vom Ende her gilt nichts als "kurz vor dem Event".
	 */
	private List<PlannedWorkout> planWeeks(Athlete athlete, EventProfile profile, List<Phase> phases,
			LocalDate startDate, LocalDate eventDate, Map<LocalDate, WeeklyAvailability> weekAvailability,
			int weeks, int loadWeeksTotal, PlanHistory history) {
		LocalDate firstMonday = startDate.with(previousOrSame(DayOfWeek.MONDAY));
		int allWeeks = eventDate == null ? Integer.MAX_VALUE : phases.size();
		List<PlannedWorkout> plan = new ArrayList<>();
		Map<Phase, Integer> weeksInPhase = new EnumMap<>(Phase.class);
		// Grundlage/Aufbau/Spitze/Tapering ohne Erholung – daran richtet sich ein neu begonnener Rhythmus aus
		List<Phase> labels = eventDate != null ? labelsFor(phases.size()) : openLabels(phases);
		int loadWeek = 0;
		// Minuten je Tag: Vergangenes aus dem, was gefahren wurde, dazu das, was dieser Plan schon vorsieht. Daraus
		// rechnen die gleitenden Zeitfenster (7 Tage gegen den Schnitt der 28 Tage davor) – nicht die Kalenderwoche.
		Map<LocalDate, Integer> daily = new java.util.HashMap<>(history.dailyMinutes());
		// dasselbe für die Belastung (TSS) – die Obergrenze der Belastung gilt, wo es gefahrene Werte gibt
		Map<LocalDate, Integer> dailyTss = new java.util.HashMap<>(history.load().dailyTss());
		LocalDate dataStart = history.dataStart() != null && history.dataStart().isBefore(startDate)
				? history.dataStart() : startDate;
		// Tage in Erholungswochen zählen nicht für den Schnitt
		java.util.Set<LocalDate> recoveryDays = new java.util.HashSet<>(history.recoveryDays());
		int lastFtpTest = -FTP_TEST_EVERY_WEEKS;
		// ohne Event: passt der Test nicht in die Woche (z. B. Start am Sonntag), kommt er in die nächste
		boolean ftpTestPending = false;
		for (int weekIndex = 0; weekIndex < weeks; weekIndex++) {
			LocalDate monday = firstMonday.plusWeeks(weekIndex);
			WeeklyAvailability availability = weekAvailability.getOrDefault(monday, athlete.getAvailability());
			double weeklyHours = availability.totalHours();
			int weeksUntilEvent = eventDate == null ? Integer.MAX_VALUE : allWeeks - 1 - weekIndex;
			followPastWeek(phases, labels, weekIndex, monday, history);
			boolean returning = adaptPhase(phases, labels, weekIndex, monday, history, weeksUntilEvent,
					daily, recoveryDays, dataStart);
			Phase phase = phases.get(weekIndex);

			List<LocalDate> trainingDays = monday.datesUntil(monday.plusWeeks(1))
					.filter(day -> !day.isBefore(startDate) && (eventDate == null || day.isBefore(eventDate)))
					.filter(day -> availableMinutes(availability, day) > 0)
					.toList();
			// Laufende Woche: nur noch die Tage ab heute planen – was davor war, ist gefahren oder ausgefallen
			boolean currentWeek = history.isCurrentWeek(monday);
			if (currentWeek) {
				trainingDays = trainingDays.stream().filter(day -> !day.isBefore(history.today())).toList();
			}
			// Laufende Woche: Waren die Tage davor alle Trainingstage, muss unter den restlichen ein Ruhetag sein –
			// sonst gäbe es in dieser Woche gar keinen. Eine kurze Fahrt (z. B. zur Arbeit) macht aus einem Ruhetag
			// keinen Trainingstag.
			int trainedBefore = 0;
			java.util.Set<LocalDate> fixedDays = java.util.Set.of();
			if (currentWeek) {
				for (LocalDate day = monday; day.isBefore(history.today()); day = day.plusDays(1)) {
					if (history.dailyMinutes().getOrDefault(day, 0) >= MIN_CAPPED_RIDE
							|| history.doneHard().days().contains(day)) {
						trainedBefore++;
					}
				}
				fixedDays = history.fixedMinutes().entrySet().stream().filter(entry -> entry.getValue() > 0)
						.map(Map.Entry::getKey).collect(java.util.stream.Collectors.toSet());
			}
			trainingDays = withRestDay(trainingDays, availability, trainedBefore, fixedDays);

			if (weeksUntilEvent == 0) {
				plan.addAll(weekPlanner.planEventWeek(availability, trainingDays, eventDate, profile));
				continue;
			}

			boolean ftpTest = !returning && (isFtpTestWeek(phases, weekIndex, allWeeks, weeksUntilEvent, lastFtpTest)
					|| (ftpTestPending && phase != Phase.RECOVERY));
			if (ftpTest) {
				lastFtpTest = weekIndex;
			}

			int step = progressionStep(athlete.getLevel(), phase, weeksInPhase.getOrDefault(phase, 0),
					profile.goal());
			weeksInPhase.merge(phase, 1, Integer::sum);

			List<WorkoutType> hardWorkouts = returning ? List.of() // Wiedereinstieg nach Krankheit: nichts Hartes
					: hardWorkoutsFor(athlete.getLevel(), profile.focus(), phase, weekIndex, weeksUntilEvent,
							weeklyHours, ftpTest, profile.goal());
			// Vorwoche deutlich härter als geplant: kein Zuwachs gegenüber dem Schnitt, eine harte Einheit weniger
			boolean overreached = false;
			if (history.applies(monday) && isLoadPhase(phase)) {
				var previous = history.before(monday);
				overreached = previous != null && previous.overreached() && !ftpTest;
			}
			if (currentWeek) {
				// Harte Einheiten, die diese Woche schon gefahren wurden, zählen mit – sonst gäbe es dieselbe harte
				// Einheit gleich noch einmal (am Tag danach)
				hardWorkouts = withoutDoneHard(hardWorkouts, history.doneHard().types());
				var done = history.currentWeek();
				// Schon so viel gefahren wie die ganze Woche vorsieht: der Rest der Woche bleibt locker
				if (done.plannedTss() >= PlanHistory.MIN_PLANNED_TSS_FOR_RATIO && done.actualTss() >= done.plannedTss()
						&& !ftpTest) {
					hardWorkouts = List.of();
				}
			}
			// Gleitendes Zeitfenster: höchstens so viel in 7 Tagen, wie der Schnitt der letzten 28 Tage hergibt
			RollingCap rolling = isPastVirtualWeek(history, monday) ? null
					: rollingCap(daily, recoveryDays, dataStart, monday, phase, overreached, memoryAllowed(history, monday));
			if (rolling != null) {
				// Obergrenze der Belastung nur, wo sie auf gefahrenen Werten beruht (laufende und nächste Woche)
				boolean tssKnown = !history.load().dailyTss().isEmpty()
						&& !monday.isAfter(history.thisMonday().plusWeeks(1));
				int tssCap = tssKnown ? rollingTssCap(dailyTss, recoveryDays, dataStart, monday, phase, overreached,
						memoryAllowed(history, monday)) : Integer.MAX_VALUE;
				rolling = new RollingCap(rolling.daily(), rolling.weeklyCapMinutes(), history.fixedMinutes(), dailyTss,
						tssCap);
			}

			WeekPlan week = new WeekPlan(phase, weekIndex, step,
					volumeFactor(phase, loadWeek, startVolume(athlete.getLevel(), weeklyHours)),
					longRideMinutes(profile, phase, loadWeek, loadWeeksTotal),
					useTempoLongRide(profile, phase, loadWeek),
					hardWorkouts, rolling,
					backToBack(athlete.getLevel(), profile, phase, loadWeek),
					currentWeek ? history.doneHard().days() : java.util.Set.of(), profile.focus(),
					history.doneHard().upcomingFtpTestDays(), athlete.getLevel() != Level.BEGINNER);
			List<PlannedWorkout> planned = weekPlanner.planWeek(availability, trainingDays, week);
			if (overreached) {
				// nicht alles Gewünschte passt in die Tage: eine weniger als tatsächlich eingeplant wurde
				long placed = planned.stream().filter(weekPlanner::isHardWorkout).count();
				if (placed > 1) {
					week = new WeekPlan(week.phase(), week.weekIndex(), week.step(), week.volume(),
							week.longRideMinutes(), week.tempoLongRide(),
							hardWorkouts.subList(0, (int) placed - 1), week.rolling(), week.backToBack(),
							week.doneHardDays(), week.focus(), week.ftpTestDays(), week.specialties());
					planned = weekPlanner.planWeek(availability, trainingDays, week);
				}
			}
			if (phase == Phase.RECOVERY) {
				planned = weekPlanner.withinRecoveryLimit(planned, plan, history, monday, week, availability, trainingDays);
			}
			plan.addAll(planned);
			if (phase == Phase.RECOVERY) {
				monday.datesUntil(monday.plusWeeks(1)).forEach(recoveryDays::add);
			}
			// Vergangene Tage bleiben, wie sie wirklich waren; alles ab heute (oder ohne Historie alles) zählt geplant
			for (PlannedWorkout workout : planned) {
				if (history.isEmpty() || !workout.getDate().isBefore(history.today() == null ? history.thisMonday()
						: history.today())) {
					// feststehende Einheiten (selbst getauscht/angepasst) zählen mit ihren echten Minuten
					if (!history.fixedMinutes().containsKey(workout.getDate())) {
						Workout resolved = library.resolve(workout.getWorkoutId(), workout.getDurationMinutes())
								.orElseThrow();
						daily.merge(workout.getDate(), resolved.getDurationInMinutes(), Integer::sum);
						dailyTss.merge(workout.getDate(), resolved.getTss(), Integer::sum);
					}
				}
			}
			boolean testMissed = ftpTest
					&& planned.stream().noneMatch(workout -> workout.getWorkoutId() == WorkoutLibrary.FTP_TEST);
			// offen bleibt er, bis er eingeplant werden konnte (in Erholungswochen wird nicht getestet)
			ftpTestPending = eventDate == null && (testMissed || (ftpTestPending && !ftpTest));

			if (isLoadPhase(phase)) {
				loadWeek++;
			}
		}
		return plan;
	}

}
