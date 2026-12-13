package io.github.jakobfa.webtechproject.integration.strava;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Spricht mit der Strava-API: OAuth-Tokens tauschen und erneuern, Aktivitäten abholen.
 */
@Component
public class StravaClient {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record TokenResponse(
			@JsonProperty("access_token") String accessToken,
			@JsonProperty("refresh_token") String refreshToken,
			@JsonProperty("expires_at") long expiresAt,
			StravaAthlete athlete) {

		@Override
		public String toString() {
			return "TokenResponse[***]"; // Tokens nie ins Log
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record StravaAthlete(Long id, String firstname) {
	}

	/** Profilwerte aus GET /athlete – nur mit Erlaubnis profile:read_all gefüllt, 0 heißt "nicht eingetragen" */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record StravaProfile(Integer ftp, Double weight) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record ZoneRange(Integer min, Integer max) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record HeartRateZones(@JsonProperty("custom_zones") Boolean customZones, List<ZoneRange> zones) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Zones(@JsonProperty("heart_rate") HeartRateZones heartRate) {
	}

	private final StravaProperties properties;
	private final RestClient restClient;

	@Autowired
	public StravaClient(StravaProperties properties) {
		this(properties, RestClient.builder());
	}

	/** Für Tests: erlaubt einen vorbereiteten Builder (z. B. mit MockRestServiceServer) */
	StravaClient(StravaProperties properties, RestClient.Builder builder) {
		this.properties = properties;
		this.restClient = builder.baseUrl(properties.baseUrl()).build();
	}

	/** Tauscht den Code aus dem OAuth-Rücksprung gegen Tokens */
	public TokenResponse exchangeCode(String code) {
		return requestToken("authorization_code", "code", code);
	}

	public TokenResponse refresh(String refreshToken) {
		return requestToken("refresh_token", "refresh_token", refreshToken);
	}

	private TokenResponse requestToken(String grantType, String name, String value) {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("client_id", properties.clientId());
		form.add("client_secret", properties.clientSecret());
		form.add("grant_type", grantType);
		form.add(name, value);
		return restClient.post()
				.uri("/oauth/token")
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.body(form)
				.retrieve()
				.body(TokenResponse.class);
	}

	/** Aktivitäten, die zwischen den beiden Zeitpunkten gestartet sind (höchstens 100) */
	public List<StravaActivity> listActivities(String accessToken, Instant after, Instant before) {
		return listActivities(accessToken, after, before, 100);
	}

	/** Wie oben, mit eigener Seitengröße (Strava erlaubt bis 200) */
	public List<StravaActivity> listActivities(String accessToken, Instant after, Instant before, int perPage) {
		List<StravaActivity> activities = restClient.get()
				.uri("/api/v3/athlete/activities?after={after}&before={before}&per_page={perPage}",
						after.getEpochSecond(), before.getEpochSecond(), perPage)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(new ParameterizedTypeReference<List<StravaActivity>>() {
				});
		return activities == null ? List.of() : activities;
	}

	/**
	 * Alle Aktivitäten im Zeitraum, Seite für Seite (für die Vorgeschichte: über Monate sind es mehr als eine
	 * Seite). Höchstens maxPages Seiten à 200.
	 */
	public List<StravaActivity> listAllActivities(String accessToken, Instant after, Instant before, int maxPages) {
		final int perPage = 200;
		List<StravaActivity> all = new java.util.ArrayList<>();
		for (int page = 1; page <= maxPages; page++) {
			List<StravaActivity> activities = restClient.get()
					.uri("/api/v3/athlete/activities?after={after}&before={before}&per_page={perPage}&page={page}",
							after.getEpochSecond(), before.getEpochSecond(), perPage, page)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
					.retrieve()
					.body(new ParameterizedTypeReference<List<StravaActivity>>() {
					});
			if (activities == null || activities.isEmpty()) {
				break;
			}
			all.addAll(activities);
			if (activities.size() < perPage) {
				break;
			}
		}
		return all;
	}

	/** Ein Datenstrom einer Aktivität (key_by_type=true): {"watts": {"data": [...]}, ...} */
	@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
	public record Stream(List<Double> data) {
	}

	/** Sekundengenaue Zeit, Leistung und Puls einer Aktivität (fehlende Sensoren fehlen in der Antwort) */
	public java.util.Map<String, Stream> streams(String accessToken, long activityId) {
		java.util.Map<String, Stream> streams = restClient.get()
				.uri("/api/v3/activities/{id}/streams?keys=time,watts,heartrate&key_by_type=true", activityId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(new ParameterizedTypeReference<java.util.Map<String, Stream>>() {
				});
		return streams == null ? java.util.Map.of() : streams;
	}

	/** GPS-Punkte einer Aktivität als [Breite, Länge]; leer ohne GPS (z. B. Rolle) */
	public List<double[]> latlng(String accessToken, long activityId) {
		tools.jackson.databind.JsonNode body = restClient.get()
				.uri("/api/v3/activities/{id}/streams?keys=latlng&key_by_type=true", activityId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(tools.jackson.databind.JsonNode.class);
		List<double[]> points = new java.util.ArrayList<>();
		if (body == null) {
			return points;
		}
		for (tools.jackson.databind.JsonNode point : body.path("latlng").path("data")) {
			if (point.size() == 2 && point.get(0).isNumber() && point.get(1).isNumber()) {
				points.add(new double[] { point.get(0).asDouble(), point.get(1).asDouble() });
			}
		}
		return points;
	}

	/**
	 * Eine gespeicherte Route aus Strava (GET /athletes/{id}/routes). type: 1 Rad, 6 Gravel, 7 MTB (2–5 Laufen,
	 * Gehen …); sub_type: 1 Straße, 2 MTB, 3 Gravel, 4 Trail, 5 gemischt. Distanz und Höhenmeter in Metern.
	 */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record StravaRoute(@JsonProperty("id_str") String id, String name, Double distance,
			@JsonProperty("elevation_gain") Double elevationGain, Integer type,
			@JsonProperty("sub_type") Integer subType, Boolean starred,
			@JsonProperty("private") Boolean isPrivate) {
	}

	/** Die gespeicherten Routen des Athleten, eine Seite (private nur mit der Erlaubnis read_all) */
	public List<StravaRoute> listRoutes(String accessToken, long athleteId, int page, int perPage) {
		List<StravaRoute> routes = restClient.get()
				.uri("/api/v3/athletes/{id}/routes?page={page}&per_page={perPage}", athleteId, page, perPage)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(new ParameterizedTypeReference<List<StravaRoute>>() {
				});
		return routes == null ? List.of() : routes;
	}

	public StravaProfile profile(String accessToken) {
		return restClient.get()
				.uri("/api/v3/athlete")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(StravaProfile.class);
	}

	/** Puls- und Leistungszonen (braucht profile:read_all) */
	public Zones zones(String accessToken) {
		return restClient.get()
				.uri("/api/v3/athlete/zones")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(Zones.class);
	}

	/**
	 * Die Teile einer einzelnen Aktivität, die quaelmich braucht: Name, Beschreibung und Pendeln zum Bearbeiten der
	 * Beschreibung, Puls, Leistung und Kalorien fürs Story-Overlay (nur die Detailansicht liefert Kalorien).
	 */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record ActivityDetails(Long id, String name, String description, Boolean commute,
			@JsonProperty("average_heartrate") Double averageHeartRate,
			@JsonProperty("max_heartrate") Double maxHeartRate,
			@JsonProperty("average_watts") Double averageWatts,
			/** false = Leistung nur von Strava geschätzt (ohne Wattmesser) */
			@JsonProperty("device_watts") Boolean deviceWatts,
			Double calories,
			/** geleistete Arbeit, nur mit Leistung */
			Double kilojoules) {

		public ActivityDetails(Long id, String name, String description, Boolean commute) {
			this(id, name, description, commute, null, null, null, null, null, null);
		}

		public boolean isCommute() {
			return Boolean.TRUE.equals(commute);
		}
	}

	public ActivityDetails activity(String accessToken, long activityId) {
		return restClient.get()
				.uri("/api/v3/activities/{id}", activityId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(ActivityDetails.class);
	}

	/** Ersetzt die Beschreibung einer Aktivität (braucht activity:write) */
	public void updateDescription(String accessToken, long activityId, String description) {
		updateActivity(accessToken, activityId, description, null);
	}

	/** Ersetzt Beschreibung und/oder Titel (null = unverändert) in einem Aufruf */
	public void updateActivity(String accessToken, long activityId, String description, String name) {
		java.util.Map<String, String> body = new java.util.LinkedHashMap<>();
		if (description != null) {
			body.put("description", description);
		}
		if (name != null) {
			body.put("name", name);
		}
		restClient.put()
				.uri("/api/v3/activities/{id}", activityId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.toBodilessEntity();
	}

	/**
	 * Stand eines Uploads: Strava verarbeitet die Datei im Hintergrund. activityId ist gefüllt, sobald die
	 * Aktivität steht; error, wenn Strava die Datei ablehnt (z. B. "duplicate of activity 123")
	 */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record UploadStatus(Long id, String error, String status, @JsonProperty("activity_id") Long activityId) {
	}

	/** Lädt eine .fit-Datei als Indoor-Fahrt hoch (braucht activity:write). externalId verhindert Doppelte. */
	public UploadStatus upload(String accessToken, byte[] fit, String name, String externalId) {
		MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
		parts.add("file", new ByteArrayResource(fit) {
			@Override
			public String getFilename() {
				return "quaelmich.fit";
			}
		});
		parts.add("data_type", "fit");
		parts.add("name", name);
		parts.add("trainer", "1");
		parts.add("external_id", externalId);
		return restClient.post()
				.uri("/api/v3/uploads")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.MULTIPART_FORM_DATA)
				.body(parts)
				.retrieve()
				.body(UploadStatus.class);
	}

	public UploadStatus uploadStatus(String accessToken, long uploadId) {
		return restClient.get()
				.uri("/api/v3/uploads/{id}", uploadId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(UploadStatus.class);
	}

	/** Entzieht quaelmich den Zugriff auf das Strava-Konto */
	public void deauthorize(String accessToken) {
		restClient.post()
				.uri("/oauth/deauthorize")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.toBodilessEntity();
	}

}
