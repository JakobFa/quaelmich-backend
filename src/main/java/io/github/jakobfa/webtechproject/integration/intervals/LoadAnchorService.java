package io.github.jakobfa.webtechproject.integration.intervals;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;
import io.github.jakobfa.webtechproject.service.FormService;
import io.github.jakobfa.webtechproject.service.FormService.LoadAnchor;

/**
 * Hält den Startwert der Formkurve aktuell: Fitness und Ermüdung an einem Stichtag gut innerhalb des
 * Importfensters. Ohne ihn finge die Kurve beim Planstart (oder bei der ältesten noch gespeicherten Fahrt) bei
 * null an – wer vorher schon viel gefahren ist, sähe wochenlang viel zu müde aus. Und weil Strava-Fahrten nach
 * dem Importfenster gelöscht werden müssen, fiele ohne Startwert auch später ihre Belastung aus der Fitness.
 * <ul>
 * <li>Noch kein Startwert: einmal {@value #HISTORY_DAYS} Tage Vorgeschichte bei intervals.icu bzw. Strava holen,
 * mit den eigenen Profilwerten bewerten und daraus Fitness und Ermüdung am Stichtag rechnen.</li>
 * <li>Danach rückt der Stichtag mit den gespeicherten (frisch importierten) Daten nach.</li>
 * <li>Gab es eine Lücke (lange kein Import, Strava-Werte gelöscht), wird nur die Lücke nachgeholt.</li>
 * </ul>
 * Gespeichert werden nur die zwei berechneten Zahlen, keine Fahrten.
 */
@Service
public class LoadAnchorService {

	private static final Logger log = LoggerFactory.getLogger(LoadAnchorService.class);

	/** So weit vor heute liegt der Stichtag – sicher im Importfenster, dessen Daten gerade frisch sind */
	static final int ANCHOR_LAG_DAYS = 28;
	/** So viele Tage darf der Stichtag zurückfallen, bevor er nachrückt */
	static final int REFRESH_DAYS = 7;
	/**
	 * So viel Vorgeschichte für den ersten Startwert: knapp drei Zeitkonstanten der Fitness (42 Tage), was davor
	 * war, zählt nur noch mit wenigen Prozent
	 */
	static final int HISTORY_DAYS = 120;

	private final IntervalsIcuClient intervals;
	private final StravaService strava;
	private final PlannedWorkoutRepository plannedWorkouts;
	private final ExtraRideRepository extraRides;
	private final FormService formService;

	public LoadAnchorService(IntervalsIcuClient intervals, StravaService strava,
			PlannedWorkoutRepository plannedWorkouts, ExtraRideRepository extraRides, FormService formService) {
		this.intervals = intervals;
		this.strava = strava;
		this.plannedWorkouts = plannedWorkouts;
		this.extraRides = extraRides;
		this.formService = formService;
	}

	/**
	 * Nach einem Import aufrufen (die Fahrten im Importfenster sind dann frisch gespeichert). Antwortet eine
	 * verbundene Quelle nicht, bleibt der alte Startwert – beim nächsten Import wird es erneut versucht.
	 */
	public void refresh(Athlete athlete, Long userId, Optional<IntervalsCredentials> credentials,
			boolean stravaConnected, LocalDate today) {
		LocalDate target = today.minusDays(ANCHOR_LAG_DAYS);
		LoadAnchor anchor = FormService.anchorOf(athlete);
		if (anchor != null && !anchor.date().isBefore(target.minusDays(REFRESH_DAYS))) {
			return; // noch frisch genug
		}
		LocalDate from = anchor != null ? anchor.date().plusDays(1) : target.minusDays(HISTORY_DAYS - 1L);
		LocalDate windowStart = today.minusDays(ActivityImportService.DAYS_BACK);
		Long athleteId = athlete.getId();
		List<PlannedWorkout> workouts = plannedWorkouts.findByPlanAthleteIdAndDateBetween(athleteId, from, target);
		List<ExtraRide> stored = extraRides.findByAthleteIdAndDateBetween(athleteId, from, target);

		// im Importfenster: die gespeicherten Daten, gerade frisch abgeglichen
		Map<LocalDate, Integer> daily = new TreeMap<>(formService.actualLoad(
				workouts.stream().filter(w -> !w.getDate().isBefore(windowStart)).toList(),
				stored.stream().filter(r -> !r.getDate().isBefore(windowStart)).toList()));

		// davor: bei den Quellen nachholen (Strava-Werte sind dort gelöscht, die Vorgeschichte nie gespeichert)
		if (from.isBefore(windowStart)) {
			LocalDate gapEnd = windowStart.minusDays(1);
			Optional<List<RecordedActivity>> fetched = history(athlete, userId, credentials, stravaConnected, from,
					gapEnd);
			if (fetched.isEmpty()) {
				return;
			}
			formService.actualLoad(gapWorkouts(workouts, windowStart, credentials.isPresent(), stravaConnected),
					gapRides(fetched.get(), stored, windowStart, credentials.isPresent(), stravaConnected))
					.forEach((date, tss) -> daily.merge(date, tss, Integer::sum));
		}

		LoadAnchor next = FormService.advance(anchor, from, daily, target);
		FormService.store(athlete, next);
		log.info("Startwert der Formkurve für Athlet {} am {}: Fitness {}, Ermüdung {}", athleteId, target,
				Math.round(next.fitness()), Math.round(next.fatigue()));
	}

	/**
	 * Workouts vor dem Importfenster: Fahrten aus einer verbundenen Quelle kommen frisch geholt als Fahrt dazu,
	 * hier zählen nur abgehakte Workouts ohne Fahrt und solche aus einer nicht mehr verbundenen Quelle
	 */
	static List<PlannedWorkout> gapWorkouts(List<PlannedWorkout> workouts, LocalDate windowStart,
			boolean intervalsConnected, boolean stravaConnected) {
		return workouts.stream().filter(w -> w.getDate().isBefore(windowStart))
				.filter(w -> w.getActivityId() == null
						|| !fromConnectedSource(w.getActivityId(), intervalsConnected, stravaConnected))
				.toList();
	}

	/** Fahrten vor dem Importfenster: die frisch geholten plus gespeicherte aus nicht mehr verbundenen Quellen */
	static List<ExtraRide> gapRides(List<RecordedActivity> fetched, List<ExtraRide> stored, LocalDate windowStart,
			boolean intervalsConnected, boolean stravaConnected) {
		List<ExtraRide> rides = new ArrayList<>();
		for (RecordedActivity activity : fetched) {
			if (activity.date().isBefore(windowStart)) {
				ExtraRide ride = new ExtraRide(null, activity.id());
				ActivityImportService.apply(ride, activity);
				rides.add(ride);
			}
		}
		stored.stream().filter(r -> r.getDate().isBefore(windowStart))
				.filter(r -> r.getActivityId() == null
						|| !fromConnectedSource(r.getActivityId(), intervalsConnected, stravaConnected))
				.forEach(rides::add);
		return rides;
	}

	private static boolean fromConnectedSource(String activityId, boolean intervalsConnected,
			boolean stravaConnected) {
		return RecordedActivity.isFromStrava(activityId) ? stravaConnected : intervalsConnected;
	}

	/** Alle Fahrten des Zeitraums aus den verbundenen Quellen, doppelte zusammengeführt; leer bei einem Ausfall */
	private Optional<List<RecordedActivity>> history(Athlete athlete, Long userId,
			Optional<IntervalsCredentials> credentials, boolean stravaConnected, LocalDate from, LocalDate to) {
		Integer ftp = athlete.getFtp();
		Integer thresholdHeartRate = athlete.getEffectiveThresholdHeartRate();
		List<RecordedActivity> fromIntervals = List.of();
		if (credentials.isPresent()) {
			try {
				fromIntervals = intervals.listActivities(credentials.get(), from, to).stream()
						.filter(IntervalsActivity::isUsable)
						.map(activity -> activity.toRecordedActivity(ftp, thresholdHeartRate)).toList();
			} catch (RestClientException e) {
				log.warn("intervals.icu-Vorgeschichte nicht abrufbar: {}", e.getMessage());
				return Optional.empty();
			}
		}
		List<RecordedActivity> fromStrava = List.of();
		if (stravaConnected) {
			var answer = strava.historyRides(userId, from, to, ftp, thresholdHeartRate);
			if (answer.isEmpty()) {
				return Optional.empty();
			}
			fromStrava = answer.get();
		}
		return Optional.of(ActivityImportService.merge(fromIntervals, fromStrava));
	}

}
