package io.github.jakobfa.webtechproject.service;

import static io.github.jakobfa.webtechproject.service.PlanPhases.isLoadPhase;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import io.github.jakobfa.webtechproject.model.Phase;

/**
 * Rechnet mit dem, was gefahren (und schon geplant) wurde: Schnitte über gleitende Zeitfenster, Trainingsgedächtnis,
 * Spitzen und ruhige Blöcke sowie die Obergrenzen für Minuten und Belastung (TSS) je 7 Tage. Teil von
 * {@link PlanGenerator}.
 */
final class RiddenLoad {

	private RiddenLoad() {
	}

	static final int MIN_WEEKLY_GROWTH_MINUTES = 30;

	/**
	 * So weit reichen die gefahrenen Werte zurück: Fahrten aus Strava hält quaelmich nur für dieses Fenster vor
	 * (ActivityImportService.DAYS_BACK). Vergleiche über gefahrene Wochen bleiben darin, sonst zählten die Tage davor als
	 * 0 und verzerrten den Schnitt.
	 */
	static final int LOAD_HISTORY_DAYS = 42;
	/** So viele Tage vor einer Erholungswoche zählen als der Block, dessen Ermüdung sie abbauen soll */
	static final int LOAD_BLOCK_DAYS = 21;
	/** Unter so viel vom Schnitt davor gelten die letzten 3 Wochen als ruhig (kein Aufbau von Ermüdung) */
	static final double RESTED_BLOCK_RATIO = PlanParameters.DEFAULT.restedBlockRatio();

	/** Akute Spitze: die letzten 14 Tage gegen den Schnitt der 4 Wochen davor */
	static final int SPIKE_DAYS = 14;
	/** Ab so viel mehr als vorher (und mindestens SPIKE_MIN_EXTRA_MINUTES pro Woche) ist es eine Spitze */
	static final double SPIKE_RATIO = PlanParameters.DEFAULT.spikeRatio();
	static final int SPIKE_MIN_EXTRA_MINUTES = PlanParameters.DEFAULT.spikeMinExtraMinutes();

	/**
	 * Minuten pro Woche im Schnitt der Tage fromBack bis toBack vor monday (je Tag höchstens BASELINE_MAX_DAY_MINUTES,
	 * ohne Tage vor dataStart und ohne die Tage in skip); null, wenn weniger als minDays gezählt wurden.
	 */
	static Double weeklyAverage(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> skip, LocalDate dataStart,
			LocalDate monday, int fromBack, int toBack, int minDays) {
		int sum = 0;
		int counted = 0;
		for (int back = fromBack; back <= toBack; back++) {
			LocalDate day = monday.minusDays(back);
			if (day.isBefore(dataStart) || skip.contains(day)) {
				continue;
			}
			sum += Math.min(daily.getOrDefault(day, 0), BASELINE_MAX_DAY_MINUTES);
			counted++;
		}
		return counted < minDays || counted == 0 ? null : sum * 7.0 / counted;
	}

	/**
	 * Hat sich vor monday Belastung aufgebaut? Nein nur, wenn die letzten 3 Wochen im Schnitt unter 90 % der 3 Wochen
	 * davor lagen (Erholungstage zählen dort nicht, sonst bremsen sie den Vergleich). Ohne genug Daten für den Vergleich:
	 * ja – dann bleibt die Erholungswoche, wie sie geplant ist.
	 */
	static boolean builtUp(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays, LocalDate dataStart,
			LocalDate monday) {
		Double recent = weeklyAverage(daily, java.util.Set.of(), dataStart, monday, 1, LOAD_BLOCK_DAYS,
				LOAD_BLOCK_DAYS);
		Double before = weeklyAverage(daily, recoveryDays, dataStart, monday, LOAD_BLOCK_DAYS + 1, LOAD_HISTORY_DAYS,
				LOAD_BLOCK_DAYS * 2 / 3);
		if (recent == null || before == null || before <= 0) {
			return true;
		}
		return recent >= before * p().restedBlockRatio();
	}

	/**
	 * Eine akute Spitze vor monday: die letzten 14 Tage deutlich über dem Schnitt der 4 Wochen davor (um mindestens
	 * 35 % und 90 min pro Woche) – z. B. ein Rennen, ein Trainingslager oder viel mehr gefahren als geplant. Ohne genug
	 * Daten: nein.
	 */
	static boolean spiked(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays, LocalDate dataStart,
			LocalDate monday) {
		Double recent = weeklyAverage(daily, java.util.Set.of(), dataStart, monday, 1, SPIKE_DAYS, SPIKE_DAYS);
		Double before = weeklyAverage(daily, recoveryDays, dataStart, monday, SPIKE_DAYS + 1, LOAD_HISTORY_DAYS,
				MEMORY_MIN_DAYS);
		if (recent == null || before == null || before <= 0) {
			return false;
		}
		return recent >= before * p().spikeRatio() && recent - before >= p().spikeMinExtraMinutes();
	}

	/**
	 * Woche des neuen Blocks, die mit monday beginnt: 1, wenn die Woche davor so ruhig war wie eine Erholungswoche
	 * (höchstens RECOVERY_ACUTE_RATIO des Schnitts der 3 Wochen vor dem Block), 2 oder 3, wenn das 2 oder 3 Wochen her
	 * ist. Gab es keine so ruhige Woche, ist die Erholung nur aufgeschoben: LOAD_WEEKS_PER_BLOCK (die nächste Woche
	 * wird Erholung). Ohne genug Daten ebenso.
	 */
	static int weeksSinceRecoveryLikeWeek(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday) {
		Double before = weeklyAverage(daily, recoveryDays, dataStart, monday, LOAD_BLOCK_DAYS + 1, LOAD_HISTORY_DAYS,
				LOAD_BLOCK_DAYS * 2 / 3);
		if (before == null || before <= 0) {
			return p().loadWeeksPerBlock();
		}
		for (int week = 1; week < p().loadWeeksPerBlock(); week++) {
			Double minutes = weeklyAverage(daily, java.util.Set.of(), dataStart, monday, 7 * (week - 1) + 1, 7 * week,
					7);
			if (minutes != null && minutes <= before * p().recoveryAcuteRatio()) {
				return week;
			}
		}
		return p().loadWeeksPerBlock();
	}

	/** Höchstens so viel der 3 Wochen davor: dann wurde eine Erholungswoche auch ruhig gefahren */
	static final double RIDDEN_RECOVERY_RATIO = 0.85;

	/**
	 * Wurde die Woche ab monday ruhig gefahren (höchstens 85 % der 3 Wochen davor)? Ohne Daten: ja – dann zählt die
	 * Erholungswoche, wie sie geplant war.
	 */
	static boolean riddenAsRecovery(Map<LocalDate, Integer> daily, LocalDate dataStart, LocalDate monday) {
		Double week = weeklyAverage(daily, java.util.Set.of(), dataStart, monday.plusWeeks(1), 1, 7, 7);
		Double before = weeklyAverage(daily, java.util.Set.of(), dataStart, monday, 1, LOAD_BLOCK_DAYS,
				LOAD_BLOCK_DAYS * 2 / 3);
		return week == null || before == null || week <= before * RIDDEN_RECOVERY_RATIO;
	}

	/**
	 * Obergrenze für jedes 7-Tage-Fenster: daily = Minuten je Tag bisher (vergangen und schon geplant),
	 * weeklyCapMinutes = so viel darf in 7 aufeinanderfolgenden Tagen höchstens zusammenkommen. Dazu dasselbe für die
	 * Belastung (dailyTss, weeklyCapTss; Integer.MAX_VALUE = keine Grenze). Zusatzfahrten (z. B. Pendeln) zählen nur,
	 * wenn sie gefahren und eingetragen sind – für künftige wird nichts freigehalten.
	 */
	record RollingCap(Map<LocalDate, Integer> daily, int weeklyCapMinutes, Map<LocalDate, Integer> fixed,
			Map<LocalDate, Integer> dailyTss, int weeklyCapTss) {

		RollingCap(Map<LocalDate, Integer> daily, int weeklyCapMinutes, Map<LocalDate, Integer> fixed) {
			this(daily, weeklyCapMinutes, fixed, Map.of(), Integer.MAX_VALUE);
		}
	}

	/** Belastungswoche: mindestens so viel TSS über dem Schnitt (wie MIN_WEEKLY_GROWTH_MINUTES bei den Minuten) */
	static final int MIN_WEEKLY_GROWTH_TSS = 25;

	/**
	 * Die Obergrenze der Belastung (TSS) in 7 Tagen – wie rollingCap für die Minuten, aus der gefahrenen Belastung.
	 * Integer.MAX_VALUE, wenn es keine gibt (zu wenig Daten, Tapering).
	 */
	static int rollingTssCap(Map<LocalDate, Integer> dailyTss, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday, Phase phase, boolean overreached, boolean withMemory) {
		if (!isLoadPhase(phase) && phase != Phase.RECOVERY) {
			return Integer.MAX_VALUE;
		}
		Double weekly = baselineWeeklyMinutes(dailyTss, recoveryDays, dataStart, monday, withMemory);
		if (weekly == null || weekly <= 0) {
			return Integer.MAX_VALUE;
		}
		int countedDays = countedDays(recoveryDays, dataStart, monday);
		double ratio = phase == Phase.RECOVERY ? p().recoveryAcuteRatio()
				: overreached ? OVERREACHED_ACUTE_RATIO
						: Math.min(p().acuteChronicRatio(), Math.max(steadyGrowthRatio(countedDays / 7.0), EARLY_MIN_RATIO));
		double cap = phase == Phase.RECOVERY ? weekly * ratio : Math.max(weekly * ratio, weekly + MIN_WEEKLY_GROWTH_TSS);
		return (int) cap;
	}

	/** Akut (7 Tage) zu chronisch (Schnitt der 28 Tage davor): ca. +7 bis 10 % pro Woche, wenn es stetig steigt */
	static final double ACUTE_CHRONIC_RATIO = PlanParameters.DEFAULT.acuteChronicRatio();
	/** Erholungswochen: so viel vom Schnitt der letzten 28 Tage */
	static final double RECOVERY_ACUTE_RATIO = PlanParameters.DEFAULT.recoveryAcuteRatio();
	/** Zu hart gefahren: kein Zuwachs über den Schnitt hinaus */
	static final double OVERREACHED_ACUTE_RATIO = 1.0;
	/** Auch mit wenig Daten darf die nächste Woche mindestens so viel über dem Schnitt liegen */
	static final double EARLY_MIN_RATIO = 1.12;
	static final int BASELINE_DAYS = 28;
	/** Mit weniger Tagen Daten gibt es noch keinen verlässlichen Schnitt – dann kein Deckel */
	static final int MIN_BASELINE_DAYS = 3;
	/**
	 * Ein einzelner Tag zählt im Schnitt höchstens so viel: Ein Rennen oder eine Ultra-Fahrt (z. B. 12 Stunden) soll die
	 * Obergrenze der Folgewochen nicht anheben – sie wären sonst ein Sprung weit über das, was sonst gefahren wird.
	 */
	static final int BASELINE_MAX_DAY_MINUTES = 360;

	/**
	 * Wie weit liegt die letzte Woche über dem Schnitt der Wochen davor, wenn der Umfang stetig um 10 % pro Woche
	 * wächst? Mit nur einer Woche Daten +10 %, mit zwei ca. +15 %, ab drei ca. +20 %. So darf der Plan am Anfang
	 * nicht schneller wachsen als später.
	 */
	static double steadyGrowthRatio(double weeksOfData) {
		double n = Math.max(weeksOfData, 0.05);
		return n * 0.1 / (1 - Math.pow(1.1, -n));
	}

	/** Gedächtnis nur ohne Krankheit oder Verletzung in den Wochen, auf die es zurückgreift */
	static boolean memoryAllowed(PlanHistory history, LocalDate monday) {
		if (history.reentryMonday() != null) {
			return false;
		}
		LocalDate from = monday.minusWeeks(MEMORY_WEEKS + 4L);
		return history.weeks().entrySet().stream()
				.noneMatch(entry -> !entry.getKey().isBefore(from) && entry.getValue().sickDays() > 0);
	}

	static boolean isPastVirtualWeek(PlanHistory history, LocalDate monday) {
		return !history.isEmpty() && monday.isBefore(history.thisMonday());
	}

	/**
	 * Trainingsgedächtnis: Fitness baut sich über Wochen ab, nicht über Tage. Nach einer Off-Season oder ein paar
	 * ruhigen Wochen zählt deshalb auch das beste 28-Tage-Fenster der letzten Wochen – je Woche Abstand um 5 %
	 * abgeschwächt (grob wie die Fitness abklingt). Nur Fenster mit genug Daten zählen, sonst würde eine kurze
	 * Spitze hochgerechnet. Nach Krankheit oder Verletzung gilt es nicht (dafür gibt es den Wiedereinstieg).
	 */
	static final int MEMORY_WEEKS = 8;
	static final double MEMORY_WEEKLY_DECAY = PlanParameters.DEFAULT.memoryWeeklyDecay();
	static final int MEMORY_MIN_DAYS = 21;

	/** Schnitt pro Woche aus den bis zu 28 Tagen vor end (ohne Erholungstage, ohne Tage vor dataStart) */
	private static Double windowAverage(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate end, int minDays) {
		int sum = 0;
		int countedDays = 0;
		for (int back = 1; back <= BASELINE_DAYS; back++) {
			LocalDate day = end.minusDays(back);
			if (day.isBefore(dataStart) || recoveryDays.contains(day)) {
				continue; // Erholungstage verfälschen den Schnitt der Belastung
			}
			sum += Math.min(daily.getOrDefault(day, 0), BASELINE_MAX_DAY_MINUTES);
			countedDays++;
		}
		return countedDays < minDays ? null : sum * 7.0 / countedDays;
	}

	/** Das Gedächtnis (siehe MEMORY_WEEKS): bestes abgeschwächtes Fenster vor monday, 0 ohne genug Daten */
	static double memoryWeeklyMinutes(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday) {
		double best = 0;
		for (int k = 1; k <= MEMORY_WEEKS; k++) {
			Double average = windowAverage(daily, recoveryDays, dataStart, monday.minusWeeks(k), MEMORY_MIN_DAYS);
			if (average != null) {
				best = Math.max(best, average * Math.pow(p().memoryWeeklyDecay(), k));
			}
		}
		return best;
	}

	/** Gezählte Tage im 28-Tage-Fenster vor monday */
	private static int countedDays(java.util.Set<LocalDate> recoveryDays, LocalDate dataStart, LocalDate monday) {
		int counted = 0;
		for (int back = 1; back <= BASELINE_DAYS; back++) {
			LocalDate day = monday.minusDays(back);
			if (!day.isBefore(dataStart) && !recoveryDays.contains(day)) {
				counted++;
			}
		}
		return counted;
	}

	/**
	 * Schnitt der Belastung pro Woche aus den bis zu 28 Tagen vor monday (ohne Erholungstage und mit hochgerechneter
	 * Kurzzeit am Anfang), mindestens das Trainingsgedächtnis; null, wenn es noch zu wenig Daten gibt.
	 */
	static Double baselineWeeklyMinutes(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday) {
		return baselineWeeklyMinutes(daily, recoveryDays, dataStart, monday, true);
	}

	static Double baselineWeeklyMinutes(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday, boolean withMemory) {
		Double recent = windowAverage(daily, recoveryDays, dataStart, monday, MIN_BASELINE_DAYS);
		if (recent == null) {
			return null;
		}
		return withMemory ? Math.max(recent, memoryWeeklyMinutes(daily, recoveryDays, dataStart, monday)) : recent;
	}

	/** Der Deckel für die 7-Tage-Fenster dieser Woche, null = keiner (zu wenig Daten, Tapering) */
	static RollingCap rollingCap(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday, Phase phase, boolean overreached) {
		return rollingCap(daily, recoveryDays, dataStart, monday, phase, overreached, true);
	}

	/** Wie oben; withMemory = false nach Krankheit oder Verletzung (dann nur die letzten 28 Tage) */
	static RollingCap rollingCap(Map<LocalDate, Integer> daily, java.util.Set<LocalDate> recoveryDays,
			LocalDate dataStart, LocalDate monday, Phase phase, boolean overreached, boolean withMemory) {
		if (!isLoadPhase(phase) && phase != Phase.RECOVERY) {
			return null;
		}
		Double weeklyAverage = baselineWeeklyMinutes(daily, recoveryDays, dataStart, monday, withMemory);
		if (weeklyAverage == null || weeklyAverage <= 0) {
			return null;
		}
		int countedDays = countedDays(recoveryDays, dataStart, monday);
		double ratio = phase == Phase.RECOVERY ? p().recoveryAcuteRatio()
				: overreached ? OVERREACHED_ACUTE_RATIO : Math.min(p().acuteChronicRatio(), Math.max(steadyGrowthRatio(countedDays / 7.0), EARLY_MIN_RATIO));
		// Belastungswochen dürfen mindestens eine halbe Stunde über den Schnitt (sonst bremst der Prozentsatz bei kleinen
		// Umfängen); Erholungswochen bleiben unter dem Schnitt
		double cap = phase == Phase.RECOVERY ? weeklyAverage * ratio
				: Math.max(weeklyAverage * ratio, weeklyAverage + MIN_WEEKLY_GROWTH_MINUTES);
		return new RollingCap(daily, (int) cap, Map.of());
	}

	/** Die Stellschrauben für diesen Lauf (in der App immer PlanParameters.DEFAULT) */
	private static PlanParameters p() {
		return PlanParameters.current();
	}
}
