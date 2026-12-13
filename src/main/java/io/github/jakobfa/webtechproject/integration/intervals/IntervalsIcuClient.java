package io.github.jakobfa.webtechproject.integration.intervals;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Spricht mit der API von intervals.icu – jeweils mit den Zugangsdaten des betreffenden Nutzers.
 * Authentifizierung per HTTP Basic Auth: Benutzername "API_KEY", Passwort = persönlicher Schlüssel.
 */
@Component
public class IntervalsIcuClient {

	private final RestClient restClient;

	@Autowired
	public IntervalsIcuClient(IntervalsProperties properties) {
		this(properties, RestClient.builder());
	}

	/** Für Tests: erlaubt einen vorbereiteten Builder (z. B. mit MockRestServiceServer) */
	IntervalsIcuClient(IntervalsProperties properties, RestClient.Builder builder) {
		this.restClient = builder.baseUrl(properties.baseUrl()).build();
	}

	/**
	 * Prüft, ob Schlüssel und Athleten-ID gültig sind, indem das Athletenprofil abgefragt wird.
	 * Liefert false bei abgelehnten Zugangsdaten; Netzwerk- oder Serverfehler werden weitergereicht.
	 */
	public boolean verify(IntervalsCredentials credentials) {
		try {
			restClient.get()
					.uri("/api/v1/athlete/{athleteId}", credentials.athleteId())
					.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
					.retrieve()
					.toBodilessEntity();
			return true;
		} catch (HttpClientErrorException e) {
			HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
			if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN || status == HttpStatus.NOT_FOUND) {
				return false;
			}
			throw e;
		}
	}

	/**
	 * Legt die Workouts im Kalender an. Workouts mit bereits bekannter external_id werden ersetzt (upsert).
	 */
	public void upsertEvents(IntervalsCredentials credentials, List<IntervalsEvent> events) {
		restClient.post()
				.uri("/api/v1/athlete/{athleteId}/events/bulk?upsert=true", credentials.athleteId())
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.contentType(MediaType.APPLICATION_JSON)
				.body(events)
				.retrieve()
				.toBodilessEntity();
	}

	/** Trägt die FTP in den Rad-Einstellungen ein – intervals.icu und der Radcomputer rechnen damit die Watt aus */
	public void updateFtp(IntervalsCredentials credentials, int ftp) {
		restClient.put()
				.uri("/api/v1/athlete/{athleteId}/sport-settings/Ride", credentials.athleteId())
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.contentType(MediaType.APPLICATION_JSON)
				.body(java.util.Map.of("ftp", ftp))
				.retrieve()
				.toBodilessEntity();
	}

	/** Löscht Workouts aus dem Kalender anhand ihrer external_id (unbekannte IDs werden ignoriert) */
	public void deleteEvents(IntervalsCredentials credentials, List<String> externalIds) {
		restClient.put()
				.uri("/api/v1/athlete/{athleteId}/events/bulk-delete", credentials.athleteId())
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.contentType(MediaType.APPLICATION_JSON)
				.body(externalIds.stream().map(id -> java.util.Map.of("external_id", id)).toList())
				.retrieve()
				.toBodilessEntity();
	}

	/** Puls, Leistung und Kalorien einer einzelnen Aktivität, fürs Story-Overlay */
	@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
	public record ActivityDetails(
			@com.fasterxml.jackson.annotation.JsonProperty("average_heartrate") Double averageHeartRate,
			@com.fasterxml.jackson.annotation.JsonProperty("max_heartrate") Double maxHeartRate,
			@com.fasterxml.jackson.annotation.JsonProperty("icu_average_watts") Double averageWatts,
			/** false = ohne Wattmesser aufgezeichnet */
			@com.fasterxml.jackson.annotation.JsonProperty("device_watts") Boolean deviceWatts,
			Double calories,
			/** geleistete Arbeit in Joule, nur mit Leistung */
			@com.fasterxml.jackson.annotation.JsonProperty("icu_joules") Double joules) {
	}

	public ActivityDetails activity(IntervalsCredentials credentials, String activityId) {
		return restClient.get()
				.uri("/api/v1/activity/{id}", activityId)
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.retrieve()
				.body(ActivityDetails.class);
	}

	/** Ein Datenstrom einer Aktivität: {"type": "watts", "data": [...]} */
	@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
	public record Stream(String type, List<Double> data) {
	}

	/** Sekundengenaue Zeit, Leistung und Puls einer Aktivität */
	public List<Stream> streams(IntervalsCredentials credentials, String activityId) {
		List<Stream> streams = restClient.get()
				.uri("/api/v1/activity/{id}/streams?types=time,watts,heartrate", activityId)
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.retrieve()
				.body(new org.springframework.core.ParameterizedTypeReference<List<Stream>>() {
				});
		return streams == null ? List.of() : streams;
	}

	/** Datenstrom mit zwei Reihen: bei "latlng" ist data die Breite und data2 die Länge */
	@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
	public record PairStream(String type, List<Double> data, List<Double> data2) {
	}

	/** GPS-Punkte einer Aktivität als [Breite, Länge]; leer ohne GPS (z. B. Rolle) */
	public List<double[]> latlng(IntervalsCredentials credentials, String activityId) {
		List<PairStream> streams = restClient.get()
				.uri("/api/v1/activity/{id}/streams?types=latlng", activityId)
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.retrieve()
				.body(new ParameterizedTypeReference<List<PairStream>>() {
				});
		List<double[]> points = new java.util.ArrayList<>();
		if (streams == null) {
			return points;
		}
		streams.stream().filter(stream -> "latlng".equals(stream.type()) && stream.data() != null
				&& stream.data2() != null && stream.data().size() == stream.data2().size()).findFirst()
				.ifPresent(stream -> {
					for (int i = 0; i < stream.data().size(); i++) {
						Double lat = stream.data().get(i);
						Double lng = stream.data2().get(i);
						if (lat != null && lng != null) {
							points.add(new double[] { lat, lng });
						}
					}
				});
		return points;
	}

	/** Aktivitäten im Zeitraum (beide Tage eingeschlossen) */
	public List<IntervalsActivity> listActivities(IntervalsCredentials credentials, LocalDate oldest, LocalDate newest) {
		List<IntervalsActivity> activities = restClient.get()
				.uri("/api/v1/athlete/{athleteId}/activities?oldest={oldest}&newest={newest}", credentials.athleteId(),
						oldest, newest)
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.retrieve()
				.body(new ParameterizedTypeReference<List<IntervalsActivity>>() {
				});
		return activities == null ? List.of() : activities;
	}

	/** Wellness-Tage im Zeitraum (beide Tage eingeschlossen) */
	public List<IntervalsWellness> listWellness(IntervalsCredentials credentials, LocalDate oldest, LocalDate newest) {
		List<IntervalsWellness> days = restClient.get()
				.uri("/api/v1/athlete/{athleteId}/wellness?oldest={oldest}&newest={newest}", credentials.athleteId(),
						oldest, newest)
				.header(HttpHeaders.AUTHORIZATION, basicAuth(credentials))
				.retrieve()
				.body(new ParameterizedTypeReference<List<IntervalsWellness>>() {
				});
		return days == null ? List.of() : days;
	}

	private static String basicAuth(IntervalsCredentials credentials) {
		String userAndPassword = "API_KEY:" + credentials.apiKey();
		return "Basic " + Base64.getEncoder().encodeToString(userAndPassword.getBytes(StandardCharsets.UTF_8));
	}

}
