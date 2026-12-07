package io.github.jakobfa.webtechproject.integration.intervals;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import io.github.jakobfa.webtechproject.monitoring.ErrorReporter;

/**
 * Nächtlicher Sync direkt im Backend, um 04:00 Uhr deutscher Zeit: gefahrene Einheiten abholen, die nächsten Tage an
 * intervals.icu senden, Schlaf und Erholung übernehmen. So sind die Werte der Nacht morgens schon da.
 *
 * Der GitHub-Ablauf "Nächtlicher intervals.icu-Sync" ruft denselben Sync zusätzlich auf (GitHub startet ihn oft erst
 * mittags) und fängt so einen ausgefallenen Lauf auf. Doppelt schadet nicht: Workouts werden per fester ID je Tag
 * ersetzt, bekannte Fahrten übersprungen, Schlafwerte überschrieben.
 *
 * Nicht mit Testdaten (Staging): sonst landen Testpläne in echten intervals.icu-Kalendern.
 */
@Component
public class IntervalsNightlySchedule {

	private static final Logger log = LoggerFactory.getLogger(IntervalsNightlySchedule.class);

	private final IntervalsAutoSyncService autoSync;
	private final ErrorReporter errorReporter;
	private final boolean demoData;

	public IntervalsNightlySchedule(IntervalsAutoSyncService autoSync, ErrorReporter errorReporter,
			@Value("${app.demo.enabled:false}") boolean demoData) {
		this.autoSync = autoSync;
		this.errorReporter = errorReporter;
		this.demoData = demoData;
	}

	/** "-" in INTERVALS_NIGHTLY_CRON schaltet den Lauf ab */
	@Scheduled(cron = "${app.intervals.nightly-cron:0 0 4 * * *}", zone = "Europe/Berlin")
	public void run() {
		if (demoData) {
			return;
		}
		try {
			autoSync.syncAll();
		} catch (RuntimeException e) {
			// Fehler einzelner Nutzer fängt syncAll selbst ab; hier landet nur, was den ganzen Lauf stoppt
			log.warn("Nächtlicher Sync im Backend fehlgeschlagen: {}", e.getMessage());
			errorReporter.report("Nächtlicher Sync (Backend)", e);
		}
	}

}
