package io.github.jakobfa.webtechproject.routes;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaRoute;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.integration.strava.StravaService.StravaRoutes;
import io.github.jakobfa.webtechproject.repository.AppUserRepository;

/**
 * Eigene Runden für draußen: gespeicherte Routen aus Strava (nur gelesen, kurz zwischengespeichert) und Runden aus
 * GPX-Dateien (nur Name, Länge, Höhenmeter, Untergrund). Welche zur Einheit passt, entscheidet das Frontend.
 */
@Service
public class OutdoorRouteService {

	/** So viele GPX-Runden darf jeder speichern */
	public static final int MAX_SAVED = 50;

	/** Strava-Routen so lange im Speicher, um die Abruf-Grenzen von Strava zu schonen */
	static final Duration STRAVA_CACHE = Duration.ofMinutes(30);

	public static class LimitReachedException extends RuntimeException {
	}

	public record Route(String id, String source, String name, double distanceKm, int elevationGainMeters,
			RouteSurface surface, String url, boolean starred) {
	}

	public record Routes(boolean stravaConnected, boolean stravaPrivateRoutes, boolean stravaFailed,
			List<Route> routes) {
	}

	private record Cached(Instant at, Optional<StravaRoutes> routes) {
	}

	private final SavedRouteRepository repository;
	private final AppUserRepository users;
	private final StravaService strava;
	private final Clock clock;
	private final Map<Long, Cached> stravaCache = new ConcurrentHashMap<>();

	public OutdoorRouteService(SavedRouteRepository repository, AppUserRepository users, StravaService strava, Clock clock) {
		this.repository = repository;
		this.users = users;
		this.strava = strava;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public Routes all(Long userId) {
		List<Route> routes = new ArrayList<>();
		boolean connected = strava.isConnected(userId);
		boolean privateRoutes = false;
		boolean failed = false;
		if (connected) {
			Optional<StravaRoutes> fromStrava = stravaRoutes(userId);
			failed = fromStrava.isEmpty();
			if (fromStrava.isPresent()) {
				privateRoutes = fromStrava.get().privateIncluded();
				fromStrava.get().routes().stream().map(OutdoorRouteService::toRoute).flatMap(Optional::stream)
						.forEach(routes::add);
			}
		}
		repository.findByOwnerIdOrderByCreatedAtDesc(userId).stream().map(OutdoorRouteService::toRoute).forEach(routes::add);
		return new Routes(connected, privateRoutes, failed, routes);
	}

	private Optional<StravaRoutes> stravaRoutes(Long userId) {
		Instant now = clock.instant();
		Cached cached = stravaCache.get(userId);
		if (cached != null && cached.at().plus(STRAVA_CACHE).isAfter(now)) {
			return cached.routes();
		}
		Optional<StravaRoutes> fresh = strava.savedRoutes(userId);
		if (fresh.isPresent()) {
			stravaCache.put(userId, new Cached(now, fresh));
		}
		return fresh;
	}

	/** Strava-Routen neu laden (z. B. nach dem Anlegen einer neuen Route bei Strava) */
	public void forgetStrava(Long userId) {
		stravaCache.remove(userId);
	}

	@Transactional
	public Route save(Long userId, String name, int distanceMeters, int elevationGainMeters, RouteSurface surface) {
		if (repository.countByOwnerId(userId) >= MAX_SAVED) {
			throw new LimitReachedException();
		}
		SavedRoute route = new SavedRoute();
		route.setOwner(users.getReferenceById(userId));
		route.setName(name.strip());
		route.setDistanceMeters(distanceMeters);
		route.setElevationGainMeters(elevationGainMeters);
		route.setSurface(surface);
		route.setCreatedAt(clock.instant());
		return toRoute(repository.save(route));
	}

	@Transactional
	public boolean delete(Long userId, Long id) {
		return repository.findByIdAndOwnerId(id, userId).map(route -> {
			repository.delete(route);
			return true;
		}).orElse(false);
	}

	/** Für Kontolöschung und Export */
	@Transactional
	public void deleteAllOf(Long userId) {
		stravaCache.remove(userId);
		repository.deleteAll(repository.findByOwnerIdOrderByCreatedAtDesc(userId));
	}

	@Transactional(readOnly = true)
	public List<Route> savedOf(Long userId) {
		return repository.findByOwnerIdOrderByCreatedAtDesc(userId).stream().map(OutdoorRouteService::toRoute).toList();
	}

	private static Optional<Route> toRoute(StravaRoute route) {
		RouteSurface surface = RouteSurface.fromStrava(route.type(), route.subType());
		if (surface == null || route.id() == null || route.distance() == null || route.distance() <= 0) {
			return Optional.empty();
		}
		return Optional.of(new Route("strava-" + route.id(), "STRAVA", route.name() == null ? "Strava-Route" : route.name(),
				Math.round(route.distance() / 100.0) / 10.0,
				route.elevationGain() == null ? 0 : (int) Math.round(route.elevationGain()), surface,
				"https://www.strava.com/routes/" + route.id(), Boolean.TRUE.equals(route.starred())));
	}

	private static Route toRoute(SavedRoute route) {
		return new Route("gpx-" + route.getId(), "GPX", route.getName(),
				Math.round(route.getDistanceMeters() / 100.0) / 10.0, route.getElevationGainMeters(),
				route.getSurface(), null, false);
	}

}
