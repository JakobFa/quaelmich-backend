package io.github.jakobfa.webtechproject.integration.strava;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.intervals.SecretCipher;
import io.github.jakobfa.webtechproject.repository.AppUserRepository;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;
import io.github.jakobfa.webtechproject.service.AthleteService;

/**
 * Verwaltet die Strava-Verbindungen der Nutzer und holt ihre Radfahrten ab.
 *
 * Laut Strava-Bedingungen werden beim Trennen alle von Strava stammenden Daten gelöscht.
 */
@Service
public class StravaService {

	/**
	 * Vorschlag fürs eigene Profil aus Strava. Werte sind null, wenn sie bei Strava nicht eingetragen sind.
	 *
	 * @param profileAccess      false = ohne Erlaubnis profile:read_all verbunden → neu verbinden
	 * @param maxHeartRate       Maximalpuls
	 * @param maxHeartRateSource ZONES (aus den Strava-Pulszonen zurückgerechnet) oder ACTIVITIES (höchster
	 *                           gemessener Puls der letzten 90 Tage)
	 * @param heartRateZoneStarts Beginn von Zone 2–5 laut Strava, null ohne Zonen
	 * @param customZones        true, wenn bei Strava eigene Zonen eingetragen sind
	 */
	public record ProfileSuggestion(boolean profileAccess, Integer ftp, Double weightKg, Integer maxHeartRate,
			MaxHeartRateSource maxHeartRateSource, List<Integer> heartRateZoneStarts, boolean customZones) {

		static ProfileSuggestion noAccess() {
			return new ProfileSuggestion(false, null, null, null, null, null, false);
		}
	}

	public enum MaxHeartRateSource {
		ZONES, ACTIVITIES
	}

	/** Strava legt seine Standard-Pulszonen bei diesen Anteilen des Maximalpulses fest (Beginn Zone 2 bis 5) */
	private static final double[] STRAVA_ZONE_SHARES = { 0.65, 0.81, 0.89, 0.97 };

	/** So weit zurück wird nach dem höchsten Puls gesucht */
	static final int MAX_HEART_RATE_DAYS = 90;

	/** Wird geworfen, wenn die Strava-Anbindung auf dem Server nicht eingerichtet ist. */
	public static class NotConfiguredException extends RuntimeException {
	}

	/** Wird geworfen, wenn schon so viele Personen verbunden sind, wie Strava der App erlaubt. */
	public static class AthleteLimitException extends RuntimeException {
	}

	private static final Logger log = LoggerFactory.getLogger(StravaService.class);
	/** Token schon kurz vor Ablauf erneuern */
	private static final long REFRESH_MARGIN_SECONDS = 300;

	private final StravaConnectionRepository repository;
	private final AppUserRepository userRepository;
	private final StravaClient client;
	private final StravaProperties properties;
	private final SecretCipher cipher;
	private final AthleteService athleteService;
	private final PlannedWorkoutRepository plannedWorkoutRepository;
	private final ExtraRideRepository extraRideRepository;
	private final Clock clock;
	private final org.springframework.transaction.support.TransactionTemplate transactions;
	private final io.github.jakobfa.webtechproject.mail.DeletionNotice deletionNotice;

	public StravaService(StravaConnectionRepository repository, AppUserRepository userRepository,
			StravaClient client, StravaProperties properties, SecretCipher cipher, AthleteService athleteService,
			PlannedWorkoutRepository plannedWorkoutRepository, ExtraRideRepository extraRideRepository, Clock clock,
			org.springframework.transaction.support.TransactionTemplate transactions,
			io.github.jakobfa.webtechproject.mail.DeletionNotice deletionNotice) {
		this.deletionNotice = deletionNotice;
		this.repository = repository;
		this.userRepository = userRepository;
		this.client = client;
		this.properties = properties;
		this.cipher = cipher;
		this.athleteService = athleteService;
		this.plannedWorkoutRepository = plannedWorkoutRepository;
		this.extraRideRepository = extraRideRepository;
		this.clock = clock;
		this.transactions = transactions;
	}

	public boolean isConfigured() {
		return properties.isConfigured();
	}

	public String clientId() {
		return properties.clientId();
	}

	/** Sind alle Strava-Plätze belegt? Wer schon verbunden ist, behält seinen Platz. */
	public boolean isFullFor(Long userId) {
		return repository.findByOwnerId(userId).isEmpty() && repository.count() >= properties.maxAthletes();
	}

	public Optional<StravaConnection> findByOwner(Long userId) {
		return repository.findByOwnerId(userId);
	}

	/** Merkt sich, dass Strava gerade abgefragt wurde: Alle übernommenen Strava-Werte sind damit frisch. */
	@Transactional
	public void markSynced(Long userId) {
		repository.findByOwnerId(userId).ifPresent(connection -> connection.setLastSyncAt(Instant.now(clock)));
	}

	public boolean isConnected(Long userId) {
		return isConfigured() && repository.findByOwnerId(userId).isPresent();
	}

	/** IDs aller Nutzer mit Strava-Verbindung (für den nächtlichen Lauf) */
	public List<Long> connectedUsers() {
		if (!isConfigured()) {
			return List.of();
		}
		return repository.findAll().stream().map(connection -> connection.getOwner().getId()).toList();
	}

	/**
	 * Schließt die Anmeldung ab: tauscht den Code aus dem Rücksprung gegen Tokens und speichert sie.
	 * Lehnt Strava den Code ab, wirft der Client eine {@link HttpClientErrorException}.
	 */
	@Transactional
	public StravaConnection connect(Long userId, String code, String scope) {
		return connect(userId, code, scope, null);
	}

	/** purpose "uploads": die neue Erlaubnis gilt dem Upload der Player-Fahrten, die Beschreibung bleibt wie sie war */
	@Transactional
	public StravaConnection connect(Long userId, String code, String scope, String purpose) {
		if (!isConfigured()) {
			throw new NotConfiguredException();
		}
		if (isFullFor(userId)) {
			throw new AthleteLimitException();
		}
		StravaClient.TokenResponse tokens = client.exchangeCode(code);
		StravaConnection connection = repository.findByOwnerId(userId).orElseGet(() -> {
			StravaConnection created = new StravaConnection();
			created.setOwner(userRepository.getReferenceById(userId));
			return created;
		});
		store(connection, tokens);
		if (tokens.athlete() != null) {
			connection.setStravaAthleteId(tokens.athlete().id());
			connection.setAthleteName(tokens.athlete().firstname());
		}
		connection.setConnectedAt(clock.instant());
		connection.setScope(scope);
		// Schreibrecht wird nur über einen der beiden Schalter angefragt: Beschreibung oder Upload der Player-Fahrten
		if ("uploads".equals(purpose)) {
			connection.setUploadRides(connection.canWriteActivities());
			connection.setWriteDescriptions(connection.isWriteDescriptions() && connection.canWriteActivities());
		} else {
			connection.setWriteDescriptions(connection.canWriteActivities());
			connection.setUploadRides(connection.isUploadRides() && connection.canWriteActivities());
		}
		return repository.save(connection);
	}

	/** Wird geworfen, wenn das Schreiben ohne Erlaubnis activity:write eingeschaltet werden soll */
	public static class MissingScopeException extends RuntimeException {
	}

	/** Schalter "Training in die Strava-Beschreibung schreiben"; leer, wenn nicht verbunden */
	@Transactional
	public Optional<StravaConnection> setWriteDescriptions(Long userId, boolean enabled) {
		return repository.findByOwnerId(userId).map(connection -> {
			if (enabled && !connection.canWriteActivities()) {
				throw new MissingScopeException();
			}
			connection.setWriteDescriptions(enabled);
			return repository.save(connection);
		});
	}

	/** Schalter "Fahrten aus dem Player automatisch hochladen"; leer, wenn nicht verbunden */
	@Transactional
	public Optional<StravaConnection> setUploadRides(Long userId, boolean enabled) {
		return repository.findByOwnerId(userId).map(connection -> {
			if (enabled && !connection.canWriteActivities()) {
				throw new MissingScopeException();
			}
			connection.setUploadRides(enabled);
			return repository.save(connection);
		});
	}

	/** Wird geworfen, wenn jemand ohne Strava-Verbindung hochladen will */
	public static class NotConnectedException extends RuntimeException {
	}

	public enum UploadOutcome {
		/** Strava hat die Aktivität angelegt */
		DONE,
		/** Strava verarbeitet die Datei noch – die Aktivität erscheint gleich */
		PROCESSING,
		/** dieselbe Fahrt ist schon bei Strava */
		DUPLICATE,
		/** Strava hat die Datei abgelehnt */
		FAILED
	}

	public record RideUpload(UploadOutcome outcome, Long activityId, String message) {
	}

	/** So oft und so lange wird nach dem Hochladen auf die fertige Aktivität gewartet */
	private static final int UPLOAD_CHECKS = 5;
	private static final long UPLOAD_CHECK_MILLIS = 1000;

	/**
	 * Lädt eine aufgezeichnete Fahrt als .fit-Datei zu Strava hoch.
	 *
	 * @param externalId  eindeutig je Fahrt – so legt Strava dieselbe Fahrt nicht zweimal an
	 * @throws NotConnectedException wenn Strava nicht verbunden ist
	 * @throws MissingScopeException wenn die Erlaubnis activity:write fehlt (neu verbinden)
	 */
	public RideUpload uploadRide(Long userId, byte[] fit, String title, String externalId) {
		// nur das Holen des Tokens läuft in einer Transaktion; das Warten auf Strava (bis ca. 5 s) hält keine
		// Datenbankverbindung fest
		String accessToken = transactions.execute(status -> accessTokenForUpload(userId));
		try {
			StravaClient.UploadStatus status = client.upload(accessToken, fit, title, externalId);
			for (int check = 0; check < UPLOAD_CHECKS && !isFinished(status); check++) {
				pause(UPLOAD_CHECK_MILLIS);
				status = client.uploadStatus(accessToken, status.id());
			}
			return outcomeOf(status);
		} catch (HttpClientErrorException e) {
			log.warn("Strava hat die Fahrt von Nutzer {} abgelehnt: {}", userId, e.getStatusCode());
			return new RideUpload(UploadOutcome.FAILED, null, "Strava hat die Fahrt abgelehnt.");
		}
	}

	private String accessTokenForUpload(Long userId) {
		StravaConnection connection = repository.findByOwnerId(userId).filter(c -> isConfigured())
				.orElseThrow(NotConnectedException::new);
		if (!connection.canWriteActivities()) {
			throw new MissingScopeException();
		}
		String accessToken = validAccessToken(userId, connection);
		if (accessToken == null) {
			throw new NotConnectedException();
		}
		return accessToken;
	}

	private static boolean isFinished(StravaClient.UploadStatus status) {
		return status == null || status.activityId() != null || status.error() != null;
	}

	private static RideUpload outcomeOf(StravaClient.UploadStatus status) {
		if (status == null) {
			return new RideUpload(UploadOutcome.FAILED, null, "Strava hat nicht geantwortet.");
		}
		if (status.activityId() != null) {
			return new RideUpload(UploadOutcome.DONE, status.activityId(), null);
		}
		if (status.error() != null) {
			boolean duplicate = status.error().toLowerCase().contains("duplicate");
			return new RideUpload(duplicate ? UploadOutcome.DUPLICATE : UploadOutcome.FAILED, null, status.error());
		}
		return new RideUpload(UploadOutcome.PROCESSING, null, null);
	}

	private static void pause(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** Hat der Nutzer das Schreiben eingeschaltet und erlaubt? */
	public boolean writesDescriptions(Long userId) {
		return isConfigured() && repository.findByOwnerId(userId)
				.filter(connection -> connection.isWriteDescriptions() && connection.canWriteActivities())
				.isPresent();
	}

	/**
	 * Ändert die Beschreibung einer Strava-Aktivität. edit bekommt die bisherige Beschreibung ("" wenn leer)
	 * und liefert die neue; null heißt "nichts ändern". Pendelfahrten werden nie beschrieben. Fehler bei
	 * Strava werden nur geloggt – die Beschreibung ist ein Extra, kein Grund für einen Fehler.
	 */
	@Transactional
	public void editDescription(Long userId, long stravaActivityId,
			java.util.function.BiFunction<String, Boolean, String> edit) {
		editActivity(userId, stravaActivityId, edit, null, name -> false);
	}

	/**
	 * Wie {@link #editDescription}, setzt zusätzlich den Titel – aber nur, wenn die Fahrt noch den Standardnamen
	 * von Strava trägt ("Radfahrt am Abend") oder der neue Titel den bisherigen nur ergänzt ("Rampentest" →
	 * "Rampentest · FTP 305 W") oder replaceable ihn als früher von quaelmich gesetzt erkennt. Selbst vergebene
	 * Titel bleiben sonst stehen. title null = nicht ändern.
	 */
	@Transactional
	public void editActivity(Long userId, long stravaActivityId,
			java.util.function.BiFunction<String, Boolean, String> edit, String title,
			java.util.function.Predicate<String> replaceable) {
		if (!writesDescriptions(userId)) {
			return;
		}
		StravaConnection connection = repository.findByOwnerId(userId).orElseThrow();
		try {
			String accessToken = validAccessToken(userId, connection);
			if (accessToken == null) {
				return;
			}
			StravaClient.ActivityDetails activity = client.activity(accessToken, stravaActivityId);
			if (activity == null) {
				return;
			}
			String current = activity.description() == null ? "" : activity.description();
			String updated = edit.apply(current, activity.isCommute());
			String newDescription = updated != null && !updated.equals(current) ? updated : null;
			String newTitle = title != null && !title.equals(activity.name())
					&& (StravaActivityNames.isDefault(activity.name())
							|| activity.name() != null && !activity.name().isBlank()
									&& (title.startsWith(activity.name()) || replaceable.test(activity.name())))
					&& updated != null ? title : null;
			if (newDescription != null || newTitle != null) {
				client.updateActivity(accessToken, stravaActivityId, newDescription, newTitle);
			}
		} catch (RestClientException e) {
			log.warn("Strava-Beschreibung für Nutzer {} nicht geändert: {}", userId, e.getMessage());
		}
	}

	/** Trennt die Verbindung (auch bei Strava) und löscht alle von Strava übernommenen Fahrten. */
	@Transactional
	public void disconnect(Long userId) {
		disconnect(userId, true);
	}

	/** Wie {@link #disconnect(Long)}; beim Löschen des Kontos schickt dieses selbst die eine Bestätigung */
	@Transactional
	public void disconnect(Long userId, boolean notify) {
		repository.findByOwnerId(userId).ifPresent(connection -> {
			try {
				client.deauthorize(cipher.decrypt(connection.getEncryptedAccessToken()));
			} catch (RestClientException e) {
				log.info("Strava-Zugriff für Nutzer {} konnte nicht entzogen werden: {}", userId, e.getMessage());
			}
			removeConnectionAndData(userId, connection, notify);
		});
	}

	/**
	 * Radfahrten im Zeitraum (beide Tage eingeschlossen). Leer, wenn nicht verbunden oder Strava gerade
	 * nicht erreichbar ist – ein Strava-Problem soll den Import aus intervals.icu nicht verhindern.
	 */
	@Transactional
	/** Sekundenwerte einer Strava-Fahrt; leer ohne Verbindung oder bei Fehlern */
	public Optional<io.github.jakobfa.webtechproject.integration.ActivityStream> stream(Long userId,
			long stravaActivityId) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			var streams = client.streams(accessToken, stravaActivityId);
			return Optional.of(io.github.jakobfa.webtechproject.integration.ActivityStream.of(
					dataOf(streams.get("time")), dataOf(streams.get("watts")), dataOf(streams.get("heartrate"))));
		} catch (RestClientException e) {
			log.warn("Strava-Datenstrom für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	/** GPS-Punkte einer Strava-Fahrt; leer ohne Verbindung, ohne GPS oder bei Fehlern */
	public Optional<List<double[]>> route(Long userId, long stravaActivityId) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			return Optional.of(client.latlng(accessToken, stravaActivityId));
		} catch (RestClientException e) {
			log.warn("Strava-Route für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	/** Detailansicht einer Aktivität (Puls, Leistung, Kalorien); leer ohne Verbindung oder wenn Strava nicht antwortet */
	public Optional<StravaClient.ActivityDetails> activityDetails(Long userId, long stravaActivityId) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			return Optional.ofNullable(client.activity(accessToken, stravaActivityId));
		} catch (RestClientException e) {
			log.warn("Strava-Aktivität für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	/** So viele Seiten à 100 Routen holt quaelmich höchstens */
	static final int ROUTE_MAX_PAGES = 2;

	/** Gespeicherte Routen aus Strava und ob private dabei sind (Erlaubnis read_all) */
	public record StravaRoutes(List<StravaClient.StravaRoute> routes, boolean privateIncluded) {
	}

	/**
	 * Die gespeicherten Routen des Nutzers bei Strava. Leer ohne Verbindung oder wenn Strava nicht antwortet. Wird
	 * nicht gespeichert, nur kurz zwischengespeichert (siehe RouteService).
	 */
	public Optional<StravaRoutes> savedRoutes(Long userId) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty() || connection.get().getStravaAthleteId() == null) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			List<StravaClient.StravaRoute> all = new java.util.ArrayList<>();
			for (int page = 1; page <= ROUTE_MAX_PAGES; page++) {
				List<StravaClient.StravaRoute> routes = client.listRoutes(accessToken,
						connection.get().getStravaAthleteId(), page, 100);
				all.addAll(routes);
				if (routes.size() < 100) {
					break;
				}
			}
			return Optional.of(new StravaRoutes(all, connection.get().canReadPrivateRoutes()));
		} catch (RestClientException e) {
			log.warn("Strava-Routen für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	private static List<Double> dataOf(StravaClient.Stream stream) {
		return stream == null ? null : stream.data();
	}

	/** So viele Seiten à 200 Aktivitäten holt die Vorgeschichte höchstens */
	static final int HISTORY_MAX_PAGES = 5;

	/**
	 * Fahrten eines längeren Zeitraums für die Vorgeschichte der Formkurve, mit TSS aus den eigenen Profilwerten.
	 * Wird nicht gespeichert – nur der daraus berechnete Startwert. Leer, wenn Strava nicht antwortet.
	 */
	public Optional<List<RecordedActivity>> historyRides(Long userId, LocalDate from, LocalDate to, Integer ftp,
			Integer thresholdHeartRate) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			Instant after = from.atStartOfDay(clock.getZone()).toInstant();
			Instant before = to.plusDays(1).atStartOfDay(clock.getZone()).toInstant();
			return Optional.of(client.listAllActivities(accessToken, after, before, HISTORY_MAX_PAGES).stream()
					.filter(StravaActivity::isUsable)
					.map(activity -> activity.toRecordedActivity(ftp, thresholdHeartRate))
					.toList());
		} catch (RestClientException e) {
			log.warn("Strava-Vorgeschichte für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	public Optional<List<RecordedActivity>> recentRides(Long userId, LocalDate from, LocalDate to, Integer ftp,
			Integer thresholdHeartRate) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		try {
			String accessToken = validAccessToken(userId, connection.get());
			if (accessToken == null) {
				return Optional.empty();
			}
			Instant after = from.atStartOfDay(clock.getZone()).toInstant();
			Instant before = to.plusDays(1).atStartOfDay(clock.getZone()).toInstant();
			return Optional.of(client.listActivities(accessToken, after, before).stream()
					.filter(StravaActivity::isUsable)
					.map(activity -> activity.toRecordedActivity(ftp, thresholdHeartRate))
					.toList());
		} catch (RestClientException e) {
			log.warn("Strava-Fahrten für Nutzer {} nicht abrufbar: {}", userId, e.getMessage());
			return Optional.empty();
		}
	}

	/**
	 * Liest FTP, Gewicht und Pulszonen aus Strava. Leer, wenn nicht verbunden.
	 * Fehler beim Abruf werden weitergereicht (RestClientException).
	 */
	@Transactional
	public Optional<ProfileSuggestion> profileSuggestion(Long userId) {
		if (!isConfigured()) {
			return Optional.empty();
		}
		var connection = repository.findByOwnerId(userId);
		if (connection.isEmpty()) {
			return Optional.empty();
		}
		if (!connection.get().canReadProfile()) {
			return Optional.of(ProfileSuggestion.noAccess());
		}
		String accessToken = validAccessToken(userId, connection.get());
		if (accessToken == null) {
			return Optional.empty();
		}
		StravaClient.StravaProfile profile = client.profile(accessToken);
		Integer ftp = profile != null && profile.ftp() != null && profile.ftp() > 0 ? profile.ftp() : null;
		Double weight = profile != null && profile.weight() != null && profile.weight() > 0
				? Math.round(profile.weight() * 10) / 10.0
				: null;

		StravaClient.Zones zones = null;
		try {
			zones = client.zones(accessToken);
		} catch (RestClientException e) {
			log.warn("Strava-Pulszonen für Nutzer {} nicht lesbar: {}", userId, e.getMessage());
		}
		List<Integer> zoneStarts = zoneStarts(zones);
		boolean custom = zones != null && zones.heartRate() != null
				&& Boolean.TRUE.equals(zones.heartRate().customZones());
		Integer fromZones = maxHeartRateFromZones(zones);
		if (fromZones != null) {
			return Optional.of(new ProfileSuggestion(true, ftp, weight, fromZones, MaxHeartRateSource.ZONES,
					zoneStarts, custom));
		}
		// eigene Zonen oder keine: höchster gemessener Puls der letzten Wochen
		Integer maxSeen = maxHeartRateSeen(accessToken);
		return Optional.of(new ProfileSuggestion(true, ftp, weight, maxSeen,
				maxSeen == null ? null : MaxHeartRateSource.ACTIVITIES, zoneStarts, custom));
	}

	/** Höchster Puls aller Aktivitäten (auch Läufe) der letzten 90 Tage; null ohne Pulsdaten */
	private Integer maxHeartRateSeen(String accessToken) {
		Instant now = clock.instant();
		return client.listActivities(accessToken, now.minus(java.time.Duration.ofDays(MAX_HEART_RATE_DAYS)), now, 200)
				.stream()
				.map(StravaActivity::maxHeartRate)
				.filter(hr -> hr != null && hr >= 120 && hr <= 230)
				.max(Double::compare)
				.map(hr -> (int) Math.round(hr))
				.orElse(null);
	}

	/** Beginn von Zone 2–5 (Strava liefert 5 Zonen, Zone 1 beginnt bei 0); null, wenn unbrauchbar */
	static List<Integer> zoneStarts(StravaClient.Zones zones) {
		if (zones == null || zones.heartRate() == null || zones.heartRate().zones() == null
				|| zones.heartRate().zones().size() != 5) {
			return null;
		}
		List<Integer> starts = zones.heartRate().zones().subList(1, 5).stream().map(StravaClient.ZoneRange::min)
				.toList();
		for (int i = 0; i < starts.size(); i++) {
			Integer value = starts.get(i);
			if (value == null || value < 60 || value > 230 || (i > 0 && value <= starts.get(i - 1))) {
				return null;
			}
		}
		return starts;
	}

	/**
	 * Rechnet den Maximalpuls aus Stravas Standardzonen zurück: Die Zonen 2–5 beginnen dort bei 65, 81, 89 und
	 * 97 % des Maximalpulses (bei 189 also 123/153/168/183). Bei eigenen Zonen geht das nicht → null.
	 */
	static Integer maxHeartRateFromZones(StravaClient.Zones zones) {
		if (zones == null || zones.heartRate() == null || zones.heartRate().zones() == null
				|| Boolean.TRUE.equals(zones.heartRate().customZones())
				|| zones.heartRate().zones().size() != STRAVA_ZONE_SHARES.length + 1) {
			return null;
		}
		double sum = 0;
		for (int i = 0; i < STRAVA_ZONE_SHARES.length; i++) {
			Integer start = zones.heartRate().zones().get(i + 1).min();
			if (start == null || start <= 0) {
				return null;
			}
			sum += start / STRAVA_ZONE_SHARES[i];
		}
		int max = (int) Math.round(sum / STRAVA_ZONE_SHARES.length);
		return max >= 120 && max <= 230 ? max : null;
	}

	/** Liefert einen gültigen Access-Token; null, wenn der Nutzer den Zugriff bei Strava entzogen hat. */
	private String validAccessToken(Long userId, StravaConnection connection) {
		if (connection.getExpiresAt() != null
				&& connection.getExpiresAt().isAfter(clock.instant().plusSeconds(REFRESH_MARGIN_SECONDS))) {
			return cipher.decrypt(connection.getEncryptedAccessToken());
		}
		try {
			StravaClient.TokenResponse tokens = client.refresh(cipher.decrypt(connection.getEncryptedRefreshToken()));
			store(connection, tokens);
			repository.save(connection);
			return tokens.accessToken();
		} catch (HttpClientErrorException.BadRequest | HttpClientErrorException.Unauthorized e) {
			// Zugriff wurde in den Strava-Einstellungen entzogen → Verbindung und Strava-Daten löschen
			log.info("Strava-Zugriff von Nutzer {} wurde entzogen – Verbindung wird entfernt", userId);
			removeConnectionAndData(userId, connection, true);
			return null;
		}
	}

	private void store(StravaConnection connection, StravaClient.TokenResponse tokens) {
		connection.setEncryptedAccessToken(cipher.encrypt(tokens.accessToken()));
		connection.setEncryptedRefreshToken(cipher.encrypt(tokens.refreshToken()));
		connection.setExpiresAt(Instant.ofEpochSecond(tokens.expiresAt()));
	}

	private void removeConnectionAndData(Long userId, StravaConnection connection, boolean notify) {
		repository.delete(connection);
		if (notify) {
			// schriftliche Bestätigung der Löschung (API Policy §2.5)
			userRepository.findById(userId).ifPresent(user -> deletionNotice.stravaDataDeleted(user.getEmail()));
		}
		athleteService.findByOwner(userId).ifPresent(athlete -> {
			plannedWorkoutRepository
					.findByPlanAthleteIdAndActivityIdStartingWith(athlete.getId(), RecordedActivity.STRAVA_PREFIX)
					.forEach(planned -> planned.clearActivity());
			extraRideRepository.deleteByAthleteIdAndActivityIdStartingWith(athlete.getId(),
					RecordedActivity.STRAVA_PREFIX);
		});
	}

}
