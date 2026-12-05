package io.github.jakobfa.webtechproject.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.intervals.IntervalsConnectionService;
import io.github.jakobfa.webtechproject.integration.intervals.IntervalsIcuClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;

/** Gefahrene Route der zugeordneten Fahrt, für das Story-Overlay (nur die Form, ohne Karte) */
@Service
public class RouteService {

	private static final Logger log = LoggerFactory.getLogger(RouteService.class);

	private final PlannedWorkoutService plannedWorkoutService;
	private final StravaService strava;
	private final IntervalsConnectionService intervalsConnections;
	private final IntervalsIcuClient intervalsClient;

	public RouteService(PlannedWorkoutService plannedWorkoutService, StravaService strava,
			IntervalsConnectionService intervalsConnections, IntervalsIcuClient intervalsClient) {
		this.plannedWorkoutService = plannedWorkoutService;
		this.strava = strava;
		this.intervalsConnections = intervalsConnections;
		this.intervalsClient = intervalsClient;
	}

	/** Leer ohne zugeordnete Fahrt, ohne GPS (Rolle) oder wenn die Daten nicht abrufbar sind */
	public Optional<RouteShape.Route> route(Long plannedId, Long userId) {
		return plannedWorkoutService.findOwned(plannedId, userId)
				.map(planned -> planned.getActivityId())
				.flatMap(activityId -> pointsOf(activityId, userId))
				.map(RouteShape::of);
	}

	private Optional<List<double[]>> pointsOf(String id, Long userId) {
		if (RecordedActivity.isFromStrava(id)) {
			try {
				return strava.route(userId, Long.parseLong(id.substring(RecordedActivity.STRAVA_PREFIX.length())));
			} catch (NumberFormatException e) {
				return Optional.empty(); // keine echte Strava-ID (z. B. Testdaten)
			}
		}
		return intervalsConnections.credentialsOf(userId).flatMap(credentials -> {
			try {
				return Optional.of(intervalsClient.latlng(credentials, id));
			} catch (RestClientException e) {
				log.warn("intervals.icu-Route nicht abrufbar: {}", e.getMessage());
				return Optional.empty();
			}
		});
	}

}
