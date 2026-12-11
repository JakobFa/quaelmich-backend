package io.github.jakobfa.webtechproject.service;

import static io.github.jakobfa.webtechproject.service.WeekPlanner.MIN_CAPPED_RIDE;
import static io.github.jakobfa.webtechproject.service.WeekPlanner.floorToQuarterHour;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Hält jedes 7-Tage-Fenster einer Woche unter dem Deckel aus {@link RiddenLoad.RollingCap}: kürzt die lockeren
 * Tage, erst die Nebentage, die lange Ausfahrt zuletzt. Teil von {@link WeekPlanner}.
 */
final class RollingWindowFit {

	private RollingWindowFit() {
	}

	/** Feststehende Einheiten ohne bekannte Belastung: so viel TSS je Minute (gemischtes Training) */
	static final double FIXED_TSS_PER_MINUTE = 0.75;

	/**
	 * Hält jedes 7-Tage-Fenster unter dem Deckel. Die harten Einheiten bleiben. Wird ein Fenster zu voll, werden
	 * zuerst die lockeren Nebentage darin gekürzt (nicht unter {@link WeekPlanner#MIN_CAPPED_RIDE}), die lange Ausfahrt ist die
	 * wichtigste Einheit und bleibt, solange es geht. Tage vor dieser Woche (before) sind gefahren oder schon
	 * geplant und werden nicht mehr verändert.
	 */
	static void fitRollingWindow(java.util.Map<LocalDate, Integer> flexible, LocalDate longDay,
			java.util.Map<LocalDate, Integer> hardByDay, java.util.Map<LocalDate, Integer> before,
			java.util.Map<LocalDate, Integer> fixed, int cap) {
		java.util.Map<LocalDate, Integer> original = new java.util.HashMap<>(flexible);
		List<LocalDate> days = java.util.stream.Stream.concat(flexible.keySet().stream(), hardByDay.keySet().stream())
				.distinct().sorted().toList();
		for (LocalDate day : days) {
			int excess = windowMinutes(day, flexible, hardByDay, before, fixed) - cap;
			if (excess <= 0) {
				continue;
			}
			List<LocalDate> candidates = flexible.keySet().stream()
					.filter(x -> !x.equals(longDay) && !fixed.containsKey(x) && !x.isAfter(day)
							&& !x.isBefore(day.minusDays(6)))
					.sorted(Comparator.comparing((LocalDate x) -> flexible.get(x)).reversed()).toList();
			for (LocalDate candidate : candidates) {
				excess -= cut(flexible, original, candidate, excess);
			}
			if (excess > 0 && flexible.containsKey(longDay) && !longDay.isAfter(day) && !longDay.isBefore(day.minusDays(6))) {
				cut(flexible, original, longDay, excess);
			}
		}
		flexible.replaceAll((day, minutes) -> Math.min(minutes, floorToQuarterHour(minutes) < MIN_CAPPED_RIDE
				? minutes : floorToQuarterHour(minutes)));
	}

	/**
	 * Wie fitRollingWindow, aber für die Belastung: Wird ein 7-Tage-Fenster zu belastend, werden die lockeren Tage
	 * darin gekürzt (zuerst die Nebentage, die lange Ausfahrt zuletzt), um so viele Minuten lockere Fahrt, wie die
	 * überzählige Belastung ausmacht.
	 */
	static void fitRollingTss(java.util.Map<LocalDate, Integer> flexible, LocalDate longDay,
			java.util.Map<LocalDate, Integer> hardTss, java.util.Map<LocalDate, Integer> beforeTss,
			java.util.Map<LocalDate, Integer> fixed, int capTss) {
		java.util.Map<LocalDate, Integer> original = new java.util.HashMap<>(flexible);
		List<LocalDate> days = java.util.stream.Stream.concat(flexible.keySet().stream(), hardTss.keySet().stream())
				.distinct().sorted().toList();
		double rate = easyTssPerMinute();
		for (LocalDate day : days) {
			int excessTss = windowTss(day, flexible, hardTss, beforeTss, fixed) - capTss;
			if (excessTss <= 0) {
				continue;
			}
			int excess = (int) Math.ceil(excessTss / rate);
			List<LocalDate> candidates = flexible.keySet().stream()
					.filter(x -> !x.equals(longDay) && !fixed.containsKey(x) && !x.isAfter(day)
							&& !x.isBefore(day.minusDays(6)))
					.sorted(Comparator.comparing((LocalDate x) -> flexible.get(x)).reversed()).toList();
			for (LocalDate candidate : candidates) {
				excess -= cut(flexible, original, candidate, excess);
			}
			if (excess > 0 && flexible.containsKey(longDay) && !longDay.isAfter(day) && !longDay.isBefore(day.minusDays(6))) {
				cut(flexible, original, longDay, excess);
			}
		}
		flexible.replaceAll((day, minutes) -> Math.min(minutes, floorToQuarterHour(minutes) < MIN_CAPPED_RIDE
				? minutes : floorToQuarterHour(minutes)));
	}

	/** Belastung (TSS) im 7-Tage-Fenster bis day; lockere Tage mit der Belastung lockerer Grundlage */
	static int windowTss(LocalDate day, java.util.Map<LocalDate, Integer> flexible,
			java.util.Map<LocalDate, Integer> hardTss, java.util.Map<LocalDate, Integer> beforeTss,
			java.util.Map<LocalDate, Integer> fixed) {
		double sum = 0;
		double rate = easyTssPerMinute();
		for (int back = 0; back < 7; back++) {
			LocalDate x = day.minusDays(back);
			if (fixed.containsKey(x)) {
				sum += fixed.get(x) * FIXED_TSS_PER_MINUTE;
			} else if (flexible.containsKey(x) || hardTss.containsKey(x)) {
				sum += flexible.getOrDefault(x, 0) * rate + hardTss.getOrDefault(x, 0);
			} else {
				sum += beforeTss.getOrDefault(x, 0);
			}
		}
		return (int) Math.round(sum);
	}

	/** TSS je Minute lockerer Grundlage (aus der Bibliothek, 2 h) */
	static double easyTssPerMinute() {
		return EASY_TSS_PER_MINUTE;
	}

	private static final double EASY_TSS_PER_MINUTE = WorkoutLibrary.endurance(120).getTss() / 120.0;

	/** Kürzt einen lockeren Tag um höchstens excess, aber nicht unter MIN_CAPPED_RIDE (oder was er ohnehin hatte) */
	private static int cut(java.util.Map<LocalDate, Integer> flexible, java.util.Map<LocalDate, Integer> original,
			LocalDate day, int excess) {
		int floor = Math.min(original.get(day), MIN_CAPPED_RIDE);
		int cut = Math.min(excess, Math.max(0, flexible.get(day) - floor));
		flexible.put(day, flexible.get(day) - cut);
		return cut;
	}

	static int windowMinutes(LocalDate day, java.util.Map<LocalDate, Integer> flexible,
			java.util.Map<LocalDate, Integer> hardByDay, java.util.Map<LocalDate, Integer> before,
			java.util.Map<LocalDate, Integer> fixed) {
		int sum = 0;
		for (int back = 0; back < 7; back++) {
			LocalDate x = day.minusDays(back);
			if (fixed.containsKey(x)) {
				sum += fixed.get(x);
			} else if (flexible.containsKey(x) || hardByDay.containsKey(x)) {
				sum += flexible.getOrDefault(x, 0) + hardByDay.getOrDefault(x, 0);
			} else {
				sum += before.getOrDefault(x, 0);
			}
		}
		return sum;
	}
}
