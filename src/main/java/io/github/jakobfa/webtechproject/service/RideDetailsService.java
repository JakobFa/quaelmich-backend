package io.github.jakobfa.webtechproject.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.intervals.IntervalsConnectionService;
import io.github.jakobfa.webtechproject.integration.intervals.IntervalsIcuClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;

/**
 * Puls, Leistung und Kalorien der zugeordneten Fahrt fürs Story-Overlay: Sie zeigen, dass die Einheit gefahren und
 * nicht nur geplant ist. Wird bei Bedarf frisch abgerufen und nicht gespeichert (Strava erlaubt höchstens 7 Tage).
 */
@Service
public class RideDetailsService {

	private static final Logger log = LoggerFactory.getLogger(RideDetailsService.class);

	/**
	 * Gerundete Werte der Fahrt; jeder kann fehlen.
	 *
	 * @param averageWatts nur mit echtem Wattmesser
	 * @param calories     Kalorien laut Quelle, sonst die geleistete Arbeit in kJ (beim Radfahren gilt 1 kJ ≈ 1 kcal)
	 */
	public record RideDetails(Integer averageHeartRate, Integer maxHeartRate, Integer averageWatts, Integer calories) {

		boolean isEmpty() {
			return averageHeartRate == null && maxHeartRate == null && averageWatts == null && calories == null;
		}
	}

	private final PlannedWorkoutService plannedWorkoutService;
	private final StravaService strava;
	private final IntervalsConnectionService intervalsConnections;
	private final IntervalsIcuClient intervalsClient;

	public RideDetailsService(PlannedWorkoutService plannedWorkoutService, StravaService strava,
			IntervalsConnectionService intervalsConnections, IntervalsIcuClient intervalsClient) {
		this.plannedWorkoutService = plannedWorkoutService;
		this.strava = strava;
		this.intervalsConnections = intervalsConnections;
		this.intervalsClient = intervalsClient;
	}

	/** Leer ohne zugeordnete Fahrt, ohne Werte oder wenn die Daten nicht abrufbar sind */
	public Optional<RideDetails> details(Long plannedId, Long userId) {
		return plannedWorkoutService.findOwned(plannedId, userId)
				.map(planned -> planned.getActivityId())
				.flatMap(activityId -> detailsOf(activityId, userId))
				.filter(details -> !details.isEmpty());
	}

	private Optional<RideDetails> detailsOf(String id, Long userId) {
		if (RecordedActivity.isFromStrava(id)) {
			try {
				return strava.activityDetails(userId,
						Long.parseLong(id.substring(RecordedActivity.STRAVA_PREFIX.length())))
						.map(RideDetailsService::fromStrava);
			} catch (NumberFormatException e) {
				return Optional.empty(); // keine echte Strava-ID (z. B. Testdaten)
			}
		}
		return intervalsConnections.credentialsOf(userId).flatMap(credentials -> {
			try {
				return Optional.ofNullable(intervalsClient.activity(credentials, id))
						.map(RideDetailsService::fromIntervals);
			} catch (RestClientException e) {
				log.warn("intervals.icu-Aktivität nicht abrufbar: {}", e.getMessage());
				return Optional.empty();
			}
		});
	}

	static RideDetails fromStrava(StravaClient.ActivityDetails activity) {
		return new RideDetails(positive(activity.averageHeartRate()), positive(activity.maxHeartRate()),
				Boolean.TRUE.equals(activity.deviceWatts()) ? positive(activity.averageWatts()) : null,
				calories(activity.calories(), activity.kilojoules()));
	}

	static RideDetails fromIntervals(IntervalsIcuClient.ActivityDetails activity) {
		Double kilojoules = activity.joules() == null ? null : activity.joules() / 1000;
		return new RideDetails(positive(activity.averageHeartRate()), positive(activity.maxHeartRate()),
				Boolean.FALSE.equals(activity.deviceWatts()) ? null : positive(activity.averageWatts()),
				calories(activity.calories(), kilojoules));
	}

	private static Integer calories(Double calories, Double kilojoules) {
		Integer value = positive(calories);
		return value != null ? value : positive(kilojoules);
	}

	/** Gerundet; null bei fehlenden oder leeren Werten (Strava liefert z. B. 0 Kalorien ohne Puls und Leistung) */
	private static Integer positive(Double value) {
		if (value == null || value.isNaN() || value < 0.5) {
			return null;
		}
		return (int) Math.round(value);
	}

}
