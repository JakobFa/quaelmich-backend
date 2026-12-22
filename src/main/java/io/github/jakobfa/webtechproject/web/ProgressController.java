package io.github.jakobfa.webtechproject.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.jakobfa.webtechproject.auth.CurrentUser;
import io.github.jakobfa.webtechproject.service.Festive500;
import io.github.jakobfa.webtechproject.service.Festive500Service;
import io.github.jakobfa.webtechproject.service.FormService;
import io.github.jakobfa.webtechproject.service.ProgressService;
import io.github.jakobfa.webtechproject.service.ProgressService.Progress;

@RestController
public class ProgressController {

	private final ProgressService progressService;
	private final FormService formService;
	private final Festive500Service festive500;
	private final io.github.jakobfa.webtechproject.service.AiAssessmentService aiAssessments;
	private final io.github.jakobfa.webtechproject.repository.AppUserRepository users;

	public ProgressController(ProgressService progressService, FormService formService,
			Festive500Service festive500,
			io.github.jakobfa.webtechproject.service.AiAssessmentService aiAssessments,
			io.github.jakobfa.webtechproject.repository.AppUserRepository users) {
		this.progressService = progressService;
		this.formService = formService;
		this.festive500 = festive500;
		this.aiAssessments = aiAssessments;
		this.users = users;
	}

	/**
	 * Einschätzung der KI für die Planseite – nur im KI-Modus. 204, wenn es (noch) keine gibt oder der KI-Modus aus
	 * ist; fresh = false heißt: zu alt, die Planseite zeigt dann die eigene Rechnung.
	 */
	@GetMapping(path = "/me/ai-assessment")
	public ResponseEntity<io.github.jakobfa.webtechproject.service.AiAssessmentService.View> aiAssessment(
			@AuthenticationPrincipal Jwt jwt) {
		Long userId = CurrentUser.id(jwt);
		boolean aiMode = users.findById(userId).map(user -> user.isAiModeEnabled()).orElse(false);
		if (!aiMode) {
			return ResponseEntity.noContent().build();
		}
		return aiAssessments.current(userId).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
	}

	/** Fitness, Ermüdung und Form – bis heute gefahren, danach geplant. 404 ohne Plan. */
	@GetMapping(path = "/me/form")
	public ResponseEntity<FormService.FormCurve> form(@AuthenticationPrincipal Jwt jwt) {
		return formService.curveOf(CurrentUser.id(jwt))
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	/** Stand der Festive 500 am Ende dieses Tages, fürs Story-Overlay. 204 außerhalb vom 24. bis 31. Dezember. */
	@GetMapping(path = "/me/festive-500")
	public ResponseEntity<Festive500> festive500(@AuthenticationPrincipal Jwt jwt,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day) {
		return festive500.on(day, CurrentUser.id(jwt)).map(ResponseEntity::ok)
				.orElse(ResponseEntity.noContent().build());
	}

	/** Level, Erfahrungspunkte, Serie und Stand im Plan. 404, solange es kein Profil gibt. */
	@GetMapping(path = "/me/progress")
	public ResponseEntity<Progress> progress(@AuthenticationPrincipal Jwt jwt) {
		return progressService.progressOf(CurrentUser.id(jwt))
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

}
