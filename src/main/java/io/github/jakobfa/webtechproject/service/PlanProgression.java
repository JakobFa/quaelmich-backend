package io.github.jakobfa.webtechproject.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.jakobfa.webtechproject.model.EventGoal;
import io.github.jakobfa.webtechproject.model.Level;
import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.WorkoutType;
import io.github.jakobfa.webtechproject.service.EventProfile.Focus;

/**
 * Wie hart und wie viel: Steigerungsstufe der harten Workouts, Umfang je Woche, Länge und Art der langen Ausfahrt und
 * welche harten Einheiten zum Event, zur Phase, zum Level und zur Wochenzeit passen. Teil von {@link PlanGenerator}.
 */
final class PlanProgression {

	private PlanProgression() {
	}

	/** Umfang in Woche 1 und Steigerung pro Belastungswoche */
	static final double START_VOLUME = 0.7;
	static final double VOLUME_STEP = PlanParameters.DEFAULT.volumeStep();
	/** Wer nur wenig Zeit hat (bis zu dieser Wochenzeit), nutzt sie von Anfang an besser aus */
	static final double SCARCE_HOURS = 8;
	static final double SCARCE_TIME_BONUS = 0.1;

	/** Back-to-back erst bei Events ab dieser Dauer (Minuten) */
	static final int BACK_TO_BACK_EVENT_MINUTES = 480;

	/**
	 * Mit 4 bis unter 7 Wochenstunden bekommt eine Erholungswoche eine kurze, leichte Qualitätseinheit: Bei wenig
	 * Zeit bleibt sonst fast nur Ausrollen übrig. Wer mehr Zeit hat, erholt sich über den Umfang.
	 */
	static final double RECOVERY_TOUCH_MIN_HOURS = 4;
	static final double RECOVERY_TOUCH_MAX_HOURS = 7;

	/** Lange Ausfahrt: höchstens 6 h, mindestens 1:30 h */
	static final int MAX_LONG_RIDE = 360;
	static final int MIN_LONG_RIDE = 90;

	/** Unter dieser Wochenzeit Sweet-Spot-betont, darüber polarisiert */
	static final double FEW_HOURS = 6;
	static final double MANY_HOURS = 10;

	private static final Set<WorkoutType> TOO_HARD_FOR_BEGINNERS = Set.of(WorkoutType.ANAEROBIC,
			WorkoutType.SPRINT, WorkoutType.OVER_UNDER);

	/**
	 * Steigerungsstufe der harten Workouts: in Grundlage und Aufbau alle zwei Wochen eine Stufe schwerer
	 * (der Aufbau startet eine Stufe höher, damit es nach der Grundlage nicht wieder leichter wird). Die Spitze
	 * ist der härteste Block: sie beginnt eine Stufe unter ihrem Maximum und darf eine Stufe über das hinaus,
	 * was dem Level sonst zugemutet wird. Im Tapering bleibt es moderat.
	 * Einsteiger und Hobbyfahrer bleiben auf den leichteren Stufen.
	 */
	static int progressionStep(Level level, Phase phase, int weekInPhase) {
		return progressionStep(level, phase, weekInPhase, EventGoal.GOOD_TIME);
	}

	/** Vorne mitfahren: eine Stufe schwerer (auch über die Level-Grenze), ankommen: eine leichter */
	static int progressionStep(Level level, Phase phase, int weekInPhase, EventGoal goal) {
		int maxStep = switch (level) {
			case BEGINNER -> 1;
			case HOBBY -> 2;
			case AMBITIOUS -> 4;
			case PERFORMANCE -> HARDEST_STEP;
		};
		int top = phase == Phase.PEAK ? Math.min(HARDEST_STEP, maxStep + 1) : maxStep;
		int step = switch (phase) {
			case PEAK -> top - 1 + weekInPhase;
			case BUILD -> 1 + weekInPhase / 2;
			case TAPER -> 1;
			default -> weekInPhase / 2;
		};
		return switch (goal) {
			case COMPETE -> Math.min(step + 1, Math.min(top + 1, HARDEST_STEP));
			case FINISH -> Math.max(0, Math.min(step, top) - 1);
			case GOOD_TIME -> Math.min(step, top);
		};
	}

	/**
	 * Höchste Stufe in der Bibliothek (z. B. Tempo 2 × 45, Schwelle 2 × 30). Die Stufen über 3 machen die
	 * Blöcke länger statt härter, damit die Steigerung auch über lange Pläne trägt; Arten mit weniger Stufen
	 * (VO2max, Over-Unders) bleiben auf ihrer schwersten.
	 */
	static final int HARDEST_STEP = 5;

	// ---------- Umfang ----------

	/** Anteil der verfügbaren Zeit, der für lockere Fahrten genutzt wird */
	static double volumeFactor(Phase phase, int loadWeek) {
		return volumeFactor(phase, loadWeek, START_VOLUME);
	}

	/**
	 * Mit welchem Anteil der verfügbaren Zeit die erste Belastungswoche startet: je höher das Level, desto mehr.
	 * Die Zeit ist immer die Obergrenze; wer wenig davon hat, nutzt sie von Anfang an besser aus – dort ist die
	 * Zeit der Engpass, nicht die Belastbarkeit.
	 */
	static double startVolume(Level level, double weeklyHours) {
		double byLevel = switch (level) {
			case BEGINNER -> 0.5;
			case HOBBY -> 0.6;
			case AMBITIOUS -> 0.7;
			case PERFORMANCE -> 0.8;
		};
		return Math.min(1.0, weeklyHours <= SCARCE_HOURS ? byLevel + SCARCE_TIME_BONUS : byLevel);
	}

	static double volumeFactor(Phase phase, int loadWeek, double startVolume) {
		double ramp = Math.min(1.0, startVolume + p().volumeStep() * loadWeek);
		return switch (phase) {
			case RECOVERY -> p().recoveryVolume() * ramp; // Erholung: deutlich weniger als die Wochen davor
			case TAPER -> 0.6;
			// Spitze: weiter steigern statt sprunghaft auf 100 % – sonst +30 % von einer Woche zur nächsten
			case PEAK -> Math.min(1.0, ramp + p().volumeStep());
			default -> ramp;
		};
	}

	/**
	 * Ziel-Dauer der langen Ausfahrt: wächst über die Belastungswochen auf einen Anteil der Event-Dauer.
	 * Lange Events: 40 % → 75 %; mittlere: 60 % → 100 %; kurze: 90 % → 140 % (Grundlage schadet nie);
	 * Ultra: 25 % → 45 % (6 h sind ohnehin die Grenze).
	 */
	static int longRideMinutes(EventProfile profile, Phase phase, int loadWeek, int loadWeeksTotal) {
		int eventMinutes = profile.estimatedMinutes();
		double from;
		double to;
		if (profile.focus() == Focus.ULTRA) {
			from = 0.25;
			to = 0.45;
		} else if (eventMinutes >= 240) {
			from = 0.4;
			to = 0.75;
		} else if (eventMinutes >= 150) {
			from = 0.6;
			to = 1.0;
		} else {
			from = 0.9;
			to = 1.4;
		}
		double progress = loadWeeksTotal <= 1 ? 1 : Math.min(1, (double) loadWeek / (loadWeeksTotal - 1));
		double target = eventMinutes * (from + (to - from) * progress);
		target = Math.clamp(target, MIN_LONG_RIDE, MAX_LONG_RIDE);
		return switch (phase) {
			case RECOVERY -> (int) (target * p().recoveryVolume());
			case TAPER -> (int) (target * 0.5);
			default -> (int) target;
		};
	}

	/** Lange Events und Ultras: im Aufbau und in der Spitze jede zweite lange Ausfahrt mit Tempo-Blöcken */
	static boolean useTempoLongRide(EventProfile profile, Phase phase, int loadWeek) {
		boolean buildOrPeak = phase == Phase.BUILD || phase == Phase.PEAK;
		return switch (profile.goal()) {
			// ankommen zählt: lange Ausfahrten bleiben locker
			case FINISH -> false;
			// vorne mitfahren: Renntempo üben – auch bei Ultras, und bei langen Events jede Woche
			case COMPETE -> buildOrPeak && (isLongEvent(profile) || profile.focus() == Focus.ULTRA);
			// Ultras: über Stunden 65–80 % FTP halten ist genau der Reiz, den die lange Ausfahrt hier setzen soll
			case GOOD_TIME -> (isLongEvent(profile) || profile.focus() == Focus.ULTRA) && buildOrPeak
					&& loadWeek % 2 == 0;
		};
	}

	/**
	 * Zwei lange Tage hintereinander (Ermüdung tragen, Verpflegung üben) trainieren Mehrtages-Events, sind aber
	 * ein starker Reiz: nur ab Ambitioniert, bei langen Events, im Aufbau (nicht in Erholung und Tapering) und
	 * nur in jeder zweiten Belastungswoche.
	 */
	static boolean backToBack(Level level, EventProfile profile, Phase phase, int loadWeek) {
		boolean strongEnough = level == Level.AMBITIOUS || level == Level.PERFORMANCE;
		boolean longEvent = profile.focus() == Focus.ULTRA || profile.estimatedMinutes() >= BACK_TO_BACK_EVENT_MINUTES;
		boolean loadPhase = phase == Phase.BASE || phase == Phase.BUILD || phase == Phase.PEAK;
		return strongEnough && longEvent && loadPhase && loadWeek % 2 == 1;
	}

	private static boolean isLongEvent(EventProfile profile) {
		return profile.focus() == Focus.LONG_CLIMBING || profile.focus() == Focus.LONG_FLAT;
	}

	// ---------- harte Workouts ----------

	/** Harte Einheiten pro Woche nach Level und Wochenzeit */
	/** Vorne mitfahren mit genug Zeit (ab 7 h): eine harte Einheit mehr, höchstens 3 */
	static int hardSessionsPerWeek(Level level, double weeklyHours, EventGoal goal) {
		int base = hardSessionsPerWeek(level, weeklyHours);
		return switch (goal) {
			case COMPETE -> weeklyHours >= 7 ? Math.min(3, base + 1) : base;
			case FINISH, GOOD_TIME -> base;
		};
	}

	static int hardSessionsPerWeek(Level level, double weeklyHours) {
		return switch (level) {
			case BEGINNER -> weeklyHours >= MANY_HOURS ? 2 : 1;
			case HOBBY -> weeklyHours >= 4 ? 2 : 1;
			case AMBITIOUS -> weeklyHours >= MANY_HOURS ? 3 : 2;
			case PERFORMANCE -> weeklyHours >= 8 ? 3 : 2;
		};
	}

	static List<WorkoutType> hardWorkoutsFor(Level level, Focus focus, Phase phase, int weekIndex,
			int weeksUntilEvent, double weeklyHours, boolean ftpTest) {
		return hardWorkoutsFor(level, focus, phase, weekIndex, weeksUntilEvent, weeklyHours, ftpTest,
				EventGoal.GOOD_TIME);
	}

	static List<WorkoutType> hardWorkoutsFor(Level level, Focus focus, Phase phase, int weekIndex,
			int weeksUntilEvent, double weeklyHours, boolean ftpTest, EventGoal goal) {
		if (phase == Phase.RECOVERY) {
			// Erholung heißt weniger Umfang, nicht null Reiz: ab Hobby mit etwas Zeit eine kurze, leichte Einheit
			// (kleinste Stufe) hält die Beine wach – sonst fällt die Belastung um über 70 % statt um 30–50 %
			return level != Level.BEGINNER && weeklyHours >= RECOVERY_TOUCH_MIN_HOURS
					&& weeklyHours < RECOVERY_TOUCH_MAX_HOURS
					? List.of(WorkoutType.SWEET_SPOT) : List.of();
		}
		if (phase == Phase.TAPER) {
			// Woche vor dem Event: eine kurze, harte Einheit passend zum Event
			return List.of(focus == Focus.SHORT_INTENSE || focus == Focus.MIXED ? WorkoutType.VO2MAX
					: WorkoutType.THRESHOLD);
		}

		List<WorkoutType> pool = poolFor(focus, phase, level, weeklyHours);
		int count = hardSessionsPerWeek(level, weeklyHours, goal);
		long distinct = pool.stream().distinct().count();
		List<WorkoutType> result = new ArrayList<>();
		// reihum aus dem Pool, möglichst keine Art doppelt in einer Woche
		for (int i = 0; result.size() < count && i < pool.size() * 2; i++) {
			WorkoutType type = pool.get((weekIndex + i) % pool.size());
			if (!result.contains(type) || result.size() >= distinct) {
				result.add(type);
			}
		}
		if (ftpTest) {
			result.set(0, WorkoutType.FTP_TEST);
		}
		return result;
	}

	/** Welche harten Workouts zum Schwerpunkt und zur Phase passen */
	static List<WorkoutType> poolFor(Focus focus, Phase phase, Level level, double weeklyHours) {
		List<WorkoutType> pool = switch (phase) {
			case BASE -> switch (focus) {
				case LONG_FLAT, ULTRA -> List.of(WorkoutType.TEMPO, WorkoutType.SWEET_SPOT);
				default -> List.of(WorkoutType.SWEET_SPOT, WorkoutType.TEMPO);
			};
			case BUILD -> switch (focus) {
				case LONG_CLIMBING -> List.of(WorkoutType.SWEET_SPOT, WorkoutType.THRESHOLD, WorkoutType.OVER_UNDER);
				case LONG_FLAT -> List.of(WorkoutType.SWEET_SPOT, WorkoutType.TEMPO, WorkoutType.THRESHOLD);
				// auch für Ultras: ab und zu VO2max und Schwelle heben die Decke – dieselbe Wattzahl wird leichter
				case ULTRA -> List.of(WorkoutType.SWEET_SPOT, WorkoutType.THRESHOLD, WorkoutType.TEMPO,
						WorkoutType.VO2MAX);
				case MIXED -> List.of(WorkoutType.THRESHOLD, WorkoutType.OVER_UNDER, WorkoutType.VO2MAX);
				// Kriterium braucht auch im Aufbau Antritte: neben Schwelle und Over-Unders eine anaerobe Einheit im Wechsel
				case SHORT_INTENSE -> List.of(WorkoutType.VO2MAX, WorkoutType.THRESHOLD, WorkoutType.ANAEROBIC,
						WorkoutType.OVER_UNDER);
				case TIME_TRIAL -> List.of(WorkoutType.THRESHOLD, WorkoutType.SWEET_SPOT, WorkoutType.OVER_UNDER);
			};
			default -> switch (focus) { // Spitze
				case LONG_CLIMBING -> List.of(WorkoutType.THRESHOLD, WorkoutType.OVER_UNDER, WorkoutType.VO2MAX);
				case LONG_FLAT -> List.of(WorkoutType.THRESHOLD, WorkoutType.SWEET_SPOT, WorkoutType.VO2MAX);
				// Ultra: spezifisch – lange gleichmäßige Blöcke, dazu Schwelle, damit die Intensität nicht verloren geht
				case ULTRA -> List.of(WorkoutType.SWEET_SPOT, WorkoutType.THRESHOLD, WorkoutType.TEMPO);
				case MIXED -> List.of(WorkoutType.VO2MAX, WorkoutType.OVER_UNDER, WorkoutType.THRESHOLD);
				// Kriterium: Antritte und Sprints, aber genug VO2max und Over-Unders für die harten Runden dazwischen
				case SHORT_INTENSE -> List.of(WorkoutType.VO2MAX, WorkoutType.ANAEROBIC, WorkoutType.OVER_UNDER,
						WorkoutType.SPRINT);
				case TIME_TRIAL -> List.of(WorkoutType.THRESHOLD, WorkoutType.VO2MAX, WorkoutType.OVER_UNDER);
			};
		};
		if (phase == Phase.BASE && level != Level.BEGINNER) {
			// auch in der Grundlage ab und zu ein kurzer, harter Reiz (polarisiert) – etwa jede zweite Woche
			pool = List.of(pool.get(0), pool.get(1), pool.get(0), WorkoutType.VO2MAX);
		}
		return pool.stream().map(type -> adjust(type, phase, level, weeklyHours, focus)).toList();
	}

	/**
	 * Wenig Zeit: Tempo wird zu Sweet Spot (mehr Wirkung pro Minute).
	 * Viel Zeit bei Rennen, Kriterien und Zeitfahren: im Aufbau und in der Spitze polarisiert – Sweet Spot wird
	 * zu Schwelle. Für lange Events bleibt Sweet Spot, weil er genau deren Belastung trainiert.
	 * Einsteiger: keine Anaerob-, Sprint- oder Over-Under-Einheiten.
	 */
	private static WorkoutType adjust(WorkoutType type, Phase phase, Level level, double weeklyHours, Focus focus) {
		WorkoutType result = type;
		if (weeklyHours < FEW_HOURS && result == WorkoutType.TEMPO) {
			result = WorkoutType.SWEET_SPOT;
		}
		boolean raceLike = focus == Focus.MIXED || focus == Focus.SHORT_INTENSE || focus == Focus.TIME_TRIAL;
		if (weeklyHours > MANY_HOURS && phase != Phase.BASE && raceLike && result == WorkoutType.SWEET_SPOT) {
			result = WorkoutType.THRESHOLD;
		}
		if (level == Level.BEGINNER && TOO_HARD_FOR_BEGINNERS.contains(result)) {
			result = WorkoutType.THRESHOLD;
		}
		return result;
	}

	/** Die harten Einheiten der Woche ohne die, die schon gefahren wurden (je gefahrene Einheit fällt eine weg) */
	static List<WorkoutType> withoutDoneHard(List<WorkoutType> hardWorkouts, List<WorkoutType> doneTypes) {
		List<WorkoutType> remaining = new ArrayList<>(hardWorkouts);
		for (WorkoutType done : doneTypes) {
			if (!remaining.remove(done) && !remaining.isEmpty()) {
				remaining.remove(remaining.size() - 1);
			}
		}
		return remaining;
	}

	/** Die Stellschrauben für diesen Lauf (in der App immer PlanParameters.DEFAULT) */
	private static PlanParameters p() {
		return PlanParameters.current();
	}
}
