package io.github.jakobfa.webtechproject.service;

import static io.github.jakobfa.webtechproject.service.RiddenLoad.builtUp;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.riddenAsRecovery;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.spiked;
import static io.github.jakobfa.webtechproject.service.RiddenLoad.weeksSinceRecoveryLikeWeek;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.jakobfa.webtechproject.model.Phase;

/**
 * Die Phasen eines Plans (Grundlage, Aufbau, Spitze, Tapering, Erholung) Woche für Woche: der Rhythmus vom Event
 * rückwärts, die Zyklen ohne Event, der FTP-Test-Rhythmus und wie sich der Rhythmus an das Gefahrene anpasst (entfallene
 * oder vorgezogene Erholungswochen, Wiedereinstieg). Teil von {@link PlanGenerator}.
 */
final class PlanPhases {

	private PlanPhases() {
	}

	/** Ein Zyklus: 3 Wochen Grundlage, Erholung, 3 Wochen Aufbau, Erholung – danach von vorn, eine Stufe höher */
	static final List<Phase> OPEN_CYCLE = List.of(Phase.BASE, Phase.BASE, Phase.BASE, Phase.RECOVERY,
			Phase.BUILD, Phase.BUILD, Phase.BUILD, Phase.RECOVERY);

	static List<Phase> openPhases(int weeks) {
		List<Phase> phases = new ArrayList<>();
		for (int i = 0; i < weeks; i++) {
			phases.add(OPEN_CYCLE.get(i % OPEN_CYCLE.size()));
		}
		return phases;
	}

	/** Frühestens so viele Wochen nach dem letzten FTP-Test kommt der nächste */
	static final int FTP_TEST_EVERY_WEEKS = 6;

	/** Wegen zu wenig Gefahrenem wird die Erholung nur bis zu so vielen Belastungswochen am Stück aufgeschoben */
	static final int MAX_LOAD_WEEKS_AFTER_WEAK = 4;
	/** Spätestens nach so vielen Belastungswochen am Stück kommt die Erholungswoche, auch ohne Anstieg */
	static final int MAX_LOAD_WEEKS_WITHOUT_RECOVERY = PlanParameters.DEFAULT.maxLoadWeeksWithoutRecovery();

	/** Frühere Erholungswoche erst nach so vielen Belastungswochen und nicht in den letzten Wochen vor dem Event */
	static final int MIN_LOAD_WEEKS_BEFORE_EARLY_RECOVERY = 2;
	static final int MIN_WEEKS_BEFORE_EVENT_FOR_EARLY_RECOVERY = 4;

	/**
	 * Passt die Phase einer laufenden oder kommenden Woche an die Wirklichkeit an. Liefert true, wenn die Woche
	 * ein lockerer Wiedereinstieg nach Krankheit ist.
	 * <ul>
	 * <li>Wiedereinstieg: die Woche wird zur Erholungswoche, ohne harte Einheiten.</li>
	 * <li>Auf eine Belastungswoche, die zu weniger als 70 % gefahren wurde, folgt keine Erholungswoche: Man hat sich
	 * nicht überlastet, sondern zu wenig getan (oder war krank) – die Woche davor wird wiederholt.</li>
	 * <li>Ebenso, wenn die letzten 3 Wochen deutlich weniger waren als die 3 Wochen davor (siehe
	 * {@link RiddenLoad#builtUp}): z. B. nach einem Rennen oder Urlaub, auf den ruhige Wochen folgten. Dann hat sich keine
	 * Ermüdung angesammelt, die eine Erholungswoche abbauen müsste.</li>
	 * <li>Umgekehrt kommt die Erholungswoche eine Woche früher, wenn die letzten 2 Wochen deutlich mehr waren als die
	 * Wochen davor (siehe {@link RiddenLoad#spiked}).</li>
	 * </ul>
	 * Das Tapering und die Event-Woche bleiben, wie sie sind.
	 */
	static boolean adaptPhase(List<Phase> phases, List<Phase> labels, int weekIndex,
			LocalDate monday,
			PlanHistory history, int weeksUntilEvent, Map<LocalDate, Integer> daily,
			java.util.Set<LocalDate> recoveryDays, LocalDate dataStart) {
		if (!history.applies(monday) || phases.get(weekIndex) == Phase.TAPER || weeksUntilEvent <= 1) {
			return false;
		}
		if (history.isReentryWeek(monday)) {
			phases.set(weekIndex, Phase.RECOVERY);
			return true;
		}
		// (Erholungswochen können durch einen neu begonnenen Rhythmus gewandert sein)
		if (weekIndex > 0 && phases.get(weekIndex) == Phase.RECOVERY) {
			var previous = history.before(monday);
			Double recent = history.averageFulfilment(monday, PlanHistory.RECENT_WEEKS);
			// zu wenig gefahren: die Erholung höchstens einmal aufschieben – wer dauerhaft weniger fährt (z. B. unter der
			// Woche nie), bekäme sonst nie eine Erholungswoche
			boolean weak = loadWeeksBefore(phases, weekIndex) < MAX_LOAD_WEEKS_AFTER_WEAK
					&& ((previous != null && previous.fulfilment() < PlanHistory.MIN_FULFILMENT)
							|| (recent != null && recent < PlanHistory.MIN_RECENT_FULFILMENT));
			// nur, wo der Block schon größtenteils gefahren ist (laufende und nächste Woche); weiter vorn zählt der Plan
			boolean nearNow = !monday.isAfter(history.thisMonday().plusWeeks(1));
			boolean rested = nearNow && loadWeeksBefore(phases, weekIndex) < p().maxLoadWeeksWithoutRecovery()
					&& !builtUp(daily, recoveryDays, dataStart, monday);
			// zwei Erholungswochen hintereinander nie (z. B. wenn die vorige vorgezogen wurde) – außer die vorige wurde
			// gar nicht ruhig gefahren (z. B. lag sie im Urlaub mit viel Fahren)
			boolean afterRecovery = phases.get(weekIndex - 1) == Phase.RECOVERY
					&& riddenAsRecovery(daily, dataStart, monday.minusWeeks(1));
			// direkt nach einem Wiedereinstieg nicht gleich noch eine Erholungswoche
			// kurz vor dem Tapering: entfällt sie, ist bis dahin kein Platz mehr für eine – dann bleibt sie, wenn es sonst
			// zu viele Belastungswochen am Stück würden
			int taper = labels.indexOf(Phase.TAPER);
			// (die Woche direkt vor dem Tapering darf keine Erholung sein, daher ein Block plus eine Woche)
			boolean lastChance = taper > weekIndex && taper - weekIndex <= p().loadWeeksPerBlock() + 1
					&& loadWeeksBefore(phases, weekIndex) + taper - weekIndex > p().maxLoadWeeksWithoutRecovery();
			if ((weak || rested) && lastChance && !afterRecovery) {
				weak = false;
				rested = false;
			}
			if (weak || rested || afterRecovery || history.isReentryWeek(monday.minusWeeks(1))) {
				phases.set(weekIndex, labels.get(weekIndex));
				// der Rhythmus zählt neu: direkt nach einer Erholung ist das Woche 1, sonst ab der letzten Woche, die so
				// ruhig war wie eine Erholungswoche – gab es keine, kommt die Erholung nur eine Woche später
				int loaded = afterRecovery || history.isReentryWeek(monday.minusWeeks(1)) ? 1
						: weeksSinceRecoveryLikeWeek(daily, recoveryDays, dataStart, monday);
				restartAfterSkip(phases, labels, weekIndex, loaded);
			}
		}
		// Umgekehrt: deutlich mehr gefahren als in den Wochen davor – die Erholungswoche kommt eine Woche früher.
		// Für die laufende und die nächste Woche (es zählen nur die Tage vor ihrem Montag, so bleibt die Entscheidung
		// stehen, wenn die Woche beginnt), nicht kurz vor dem Event.
		boolean soon = !monday.isAfter(history.thisMonday().plusWeeks(1));
		if (soon && (phases.get(weekIndex) == Phase.BASE || phases.get(weekIndex) == Phase.BUILD)
				&& weeksUntilEvent > MIN_WEEKS_BEFORE_EVENT_FOR_EARLY_RECOVERY
				&& riddenLoadWeeksBefore(phases, weekIndex, daily, dataStart, monday) >= MIN_LOAD_WEEKS_BEFORE_EARLY_RECOVERY
				&& !history.isReentryWeek(monday.minusWeeks(1))
				&& spiked(daily, recoveryDays, dataStart, monday)) {
			phases.set(weekIndex, Phase.RECOVERY);
			restartBlocks(phases, labels, weekIndex, 0);
		}
		// Sicherung, gleich welche Regel sie gesetzt hat: nach einer ruhig gefahrenen Erholungswoche nie gleich die
		// nächste, und nie mehr als zwei hintereinander
		boolean afterTwo = weekIndex > 1 && phases.get(weekIndex - 1) == Phase.RECOVERY
				&& phases.get(weekIndex - 2) == Phase.RECOVERY;
		if (weekIndex > 0 && phases.get(weekIndex) == Phase.RECOVERY && phases.get(weekIndex - 1) == Phase.RECOVERY
				&& (afterTwo || riddenAsRecovery(daily, dataStart, monday.minusWeeks(1)))) {
			phases.set(weekIndex, labels.get(weekIndex));
			restartBlocks(phases, labels, weekIndex, 1);
		}
		return false;
	}

	private static LocalDate dataStartOf(PlanHistory history) {
		return history.dataStart() != null ? history.dataStart() : LocalDate.MIN;
	}

	/**
	 * Nach einer entfallenen Erholungswoche neu zählen (loaded wie bei restartBlocks), aber nie über
	 * MAX_LOAD_WEEKS_WITHOUT_RECOVERY Belastungswochen am Stück – auch nicht mit dem neuen Block.
	 */
	private static void restartAfterSkip(List<Phase> phases, List<Phase> labels, int weekIndex, int loaded) {
		int atLeast = loadWeeksBefore(phases, weekIndex) + 1 + p().loadWeeksPerBlock() - p().maxLoadWeeksWithoutRecovery();
		restartBlocks(phases, labels, weekIndex, Math.min(p().loadWeeksPerBlock(), Math.max(loaded, atLeast)));
	}

	/** So viele Belastungswochen, dann eine Erholungswoche (wie in phasesFor und OPEN_CYCLE) */
	static final int LOAD_WEEKS_PER_BLOCK = PlanParameters.DEFAULT.loadWeeksPerBlock();

	/**
	 * Setzt die Erholungswochen nach weekIndex neu: Weicht die Wirklichkeit vom Rhythmus ab (Erholungswoche entfallen
	 * oder vorgezogen), zählt der nächste Block ab hier – nicht weiter ab Planstart. loadedAtIndex = Belastungswochen
	 * des neuen Blocks einschließlich weekIndex (1 nach entfallener, 0 nach vorgezogener Erholung). Die Phasen selbst
	 * (labels: Grundlage, Aufbau, Spitze, Tapering) bleiben, wo sie sind; wie in phasesFor bleibt die letzte Woche
	 * vor dem Tapering Belastung (das Tapering ist selbst die Entlastung).
	 */
	static void restartBlocks(List<Phase> phases, List<Phase> labels, int weekIndex, int loadedAtIndex) {
		int end = labels.indexOf(Phase.TAPER);
		boolean taper = end >= 0;
		if (!taper) {
			end = phases.size();
		}
		int loaded = loadedAtIndex;
		for (int i = weekIndex + 1; i < end; i++) {
			boolean lastBeforeTaper = taper && i == end - 1;
			if (loaded >= p().loadWeeksPerBlock() && !lastBeforeTaper) {
				phases.set(i, Phase.RECOVERY);
				loaded = 0;
			} else {
				phases.set(i, labels.get(i));
				loaded++;
			}
		}
	}

	/**
	 * Vergangene Wochen: so, wie sie wirklich waren. Stand im gespeicherten Plan keine Erholung, wo der Rhythmus eine
	 * vorsah (entfallen), oder eine, wo er keine vorsah (vorgezogen), beginnt der Rhythmus dort neu – sonst kämen die
	 * Erholungswochen danach wieder an die alten Stellen, sobald die Woche vorbei ist.
	 */
	static void followPastWeek(List<Phase> phases, List<Phase> labels, int weekIndex, LocalDate monday,
			PlanHistory history) {
		// nur Wochen, die im gespeicherten Plan stehen – nur von denen ist bekannt, welche Phase sie wirklich hatten
		if (history.isEmpty() || !monday.isBefore(history.thisMonday()) || !history.weeks().containsKey(monday)) {
			return;
		}
		boolean wasRecovery = monday.datesUntil(monday.plusWeeks(1)).anyMatch(history.recoveryDays()::contains);
		Phase planned = phases.get(weekIndex);
		if (planned == Phase.RECOVERY && !wasRecovery && weekIndex > 0) {
			phases.set(weekIndex, labels.get(weekIndex));
			boolean afterRecovery = phases.get(weekIndex - 1) == Phase.RECOVERY;
			restartAfterSkip(phases, labels, weekIndex, afterRecovery ? 1
					: weeksSinceRecoveryLikeWeek(history.dailyMinutes(), history.recoveryDays(), dataStartOf(history),
							monday));
		} else if (isLoadPhase(planned) && wasRecovery) {
			phases.set(weekIndex, Phase.RECOVERY);
			restartBlocks(phases, labels, weekIndex, 0);
		}
	}

	/** Wie loadWeeksBefore, aber eine Erholungswoche, die nicht ruhig gefahren wurde, zählt als Belastung */
	private static int riddenLoadWeeksBefore(List<Phase> phases, int weekIndex, Map<LocalDate, Integer> daily,
			LocalDate dataStart, LocalDate monday) {
		int count = 0;
		for (int i = weekIndex - 1; i >= 0; i--) {
			boolean load = isLoadPhase(phases.get(i)) || phases.get(i) == Phase.RECOVERY
					&& !riddenAsRecovery(daily, dataStart, monday.minusWeeks(weekIndex - i));
			if (!load) {
				break;
			}
			count++;
		}
		return count;
	}

	/** Belastungswochen direkt vor weekIndex (bis zur letzten Erholungswoche) */
	private static int loadWeeksBefore(List<Phase> phases, int weekIndex) {
		int count = 0;
		for (int i = weekIndex - 1; i >= 0 && isLoadPhase(phases.get(i)); i--) {
			count++;
		}
		return count;
	}

	// ---------- Phasen ----------

	/**
	 * Phasen rückwärts vom Event: zuletzt Tapering (Event-Woche + eine Woche), davor Spitze, davor Aufbau
	 * (ca. 40 % der übrigen Wochen), ganz vorn Grundlage. Nach höchstens 3 Belastungswochen folgt eine
	 * Erholungswoche, auch in der Spitze – nur die letzte Woche vor dem Tapering bleibt Belastung (das Tapering
	 * ist selbst die Entlastung). So gibt es nie mehr als 4 harte Wochen am Stück.
	 */
	static List<Phase> phasesFor(int weeks) {
		List<Phase> phases = labelsFor(weeks);
		int loadSpan = (int) phases.stream().filter(phase -> phase != Phase.TAPER).count();
		int loaded = 0;
		for (int i = 0; i < loadSpan; i++) {
			boolean lastBeforeTaper = i == loadSpan - 1;
			if (loaded == p().loadWeeksPerBlock() && !lastBeforeTaper) {
				phases.set(i, Phase.RECOVERY);
				loaded = 0;
			} else {
				loaded++;
			}
		}
		return phases;
	}

	/** Grundlage, Aufbau, Spitze und Tapering je Woche – ohne Erholungswochen, am Eventdatum ausgerichtet */
	static List<Phase> labelsFor(int weeks) {
		int taper = weeks >= 3 ? Math.min(p().taperWeeks(), weeks - 1) : 1;
		int peak = Math.min(weeks >= 16 ? 3 : weeks >= 6 ? 2 : 1, weeks - taper);
		int rest = weeks - taper - peak;
		int build = (int) Math.round(rest * 0.4);
		int base = rest - build;
		List<Phase> labels = new ArrayList<>();
		for (int i = 0; i < weeks; i++) {
			labels.add(i < base ? Phase.BASE : i < base + build ? Phase.BUILD : i < rest + peak ? Phase.PEAK
					: Phase.TAPER);
		}
		return labels;
	}

	/** Ohne Event: die Phase, die eine Erholungswoche des Zyklus ersetzt, ist die des Blocks davor */
	static List<Phase> openLabels(List<Phase> phases) {
		List<Phase> labels = new ArrayList<>(phases);
		for (int i = 0; i < labels.size(); i++) {
			if (labels.get(i) == Phase.RECOVERY) {
				labels.set(i, i > 0 ? labels.get(i - 1) : Phase.BASE);
			}
		}
		return labels;
	}

	static boolean isLoadPhase(Phase phase) {
		return phase == Phase.BASE || phase == Phase.BUILD || phase == Phase.PEAK;
	}

	/** Erste Belastungswoche im Aufbau – dort wird die FTP neu getestet; -1, wenn es keinen Aufbau gibt */
	/**
	 * FTP-Test zu Beginn (bei Plänen ab 6 Wochen) und danach alle 6–8 Wochen – immer direkt nach einer
	 * Erholungswoche, weil man dann frisch ist. In den letzten 3 Wochen vor dem Event nicht mehr.
	 */
	static boolean isFtpTestWeek(List<Phase> phases, int weekIndex, int allWeeks, int weeksUntilEvent,
			int lastFtpTest) {
		if (weekIndex == 0) {
			return allWeeks >= 6;
		}
		boolean afterRecovery = phases.get(weekIndex - 1) == Phase.RECOVERY && isLoadPhase(phases.get(weekIndex));
		return afterRecovery && weekIndex - lastFtpTest >= FTP_TEST_EVERY_WEEKS && weeksUntilEvent >= 3;
	}

	/** Die Stellschrauben für diesen Lauf (in der App immer PlanParameters.DEFAULT) */
	private static PlanParameters p() {
		return PlanParameters.current();
	}
}
