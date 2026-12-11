package io.github.jakobfa.webtechproject.routes;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.github.jakobfa.webtechproject.auth.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Eigene Runden für draußen: Strava-Routen lesen, GPX-Runden speichern und löschen */
@RestController
public class OutdoorRouteController {

	private final OutdoorRouteService service;

	public OutdoorRouteController(OutdoorRouteService service) {
		this.service = service;
	}

	/** Länge in Metern (bis 1.000 km), Höhenmeter bis 20.000 */
	public record SaveRequest(@NotBlank @Size(max = 80) String name, @Min(500) @Max(1_000_000) int distanceMeters,
			@Min(0) @Max(20_000) int elevationGainMeters, @NotNull RouteSurface surface) {
	}

	@GetMapping(path = "/me/routes")
	public OutdoorRouteService.Routes list(@AuthenticationPrincipal Jwt jwt) {
		return service.all(CurrentUser.id(jwt));
	}

	@PostMapping(path = "/me/routes/strava/refresh")
	public OutdoorRouteService.Routes refresh(@AuthenticationPrincipal Jwt jwt) {
		Long userId = CurrentUser.id(jwt);
		service.forgetStrava(userId);
		return service.all(userId);
	}

	@PostMapping(path = "/me/routes")
	public ResponseEntity<OutdoorRouteService.Route> save(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody SaveRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.save(CurrentUser.id(jwt), request.name(),
				request.distanceMeters(), request.elevationGainMeters(), request.surface()));
	}

	@DeleteMapping(path = "/me/routes/{id}")
	public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		return service.delete(CurrentUser.id(jwt), id) ? ResponseEntity.noContent().build()
				: ResponseEntity.notFound().build();
	}

	@ExceptionHandler(OutdoorRouteService.LimitReachedException.class)
	public ResponseEntity<Void> limitReached() {
		return ResponseEntity.status(HttpStatus.CONFLICT).build();
	}

}
