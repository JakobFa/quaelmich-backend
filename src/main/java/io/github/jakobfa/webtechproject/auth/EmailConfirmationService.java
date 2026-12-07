package io.github.jakobfa.webtechproject.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.jakobfa.webtechproject.auth.AuthService.EmailAlreadyRegisteredException;
import io.github.jakobfa.webtechproject.mail.MailService;
import io.github.jakobfa.webtechproject.model.AppUser;
import io.github.jakobfa.webtechproject.repository.AppUserRepository;

/**
 * Offene Registrierung: Das Konto entsteht erst, wenn der Link aus der Mail bestätigt ist (24 Stunden gültig).
 * So kann niemand Konten mit fremden Adressen anlegen. Wer einen Einladungscode hat, braucht das nicht.
 */
@Service
public class EmailConfirmationService {

	static final Duration VALIDITY = Duration.ofHours(24);

	/** Wird geworfen, wenn der Link unbekannt, abgelaufen oder schon benutzt ist. */
	public static class InvalidLinkException extends RuntimeException {
	}

	/** Wird geworfen, wenn seit der Registrierung alle Plätze vergeben wurden. */
	public static class RegistrationFullException extends RuntimeException {
	}

	/** Wird geworfen, wenn die Mail nicht verschickt werden konnte. */
	public static class MailFailedException extends RuntimeException {
	}

	private final PendingRegistrationRepository pending;
	private final AppUserRepository users;
	private final AuthService authService;
	private final InvitationService invitations;
	private final PasswordEncoder passwordEncoder;
	private final MailService mailService;
	private final Clock clock;
	private final boolean enabled;

	public EmailConfirmationService(PendingRegistrationRepository pending, AppUserRepository users,
			AuthService authService, InvitationService invitations, PasswordEncoder passwordEncoder,
			MailService mailService, Clock clock, @Value("${app.registration.confirm-email:true}") boolean enabled) {
		this.pending = pending;
		this.users = users;
		this.authService = authService;
		this.invitations = invitations;
		this.passwordEncoder = passwordEncoder;
		this.mailService = mailService;
		this.clock = clock;
		this.enabled = enabled;
	}

	/** Muss eine Registrierung gerade per Mail bestätigt werden? Mit Einladungscode nicht. */
	public boolean isRequired() {
		return enabled && !invitations.isInviteRequired();
	}

	/** Merkt sich die Registrierung und verschickt den Link. Ohne Mail bleibt nichts gespeichert. */
	@Transactional
	public void request(String email, String password) {
		String normalized = AuthService.normalize(email);
		if (users.existsByEmail(normalized)) {
			throw new EmailAlreadyRegisteredException();
		}
		String token = PasswordResetService.newToken();
		pending.save(new PendingRegistration(normalized, passwordEncoder.encode(password),
				PasswordResetService.hash(token), clock.instant().plus(VALIDITY)));
		String link = mailService.frontendUrl("/registrierung-bestaetigen?token=" + token);
		if (!mailService.send(normalized, "Bestätige deine E-Mail für quaelmich", text(link), html(link))) {
			throw new MailFailedException();
		}
	}

	/** Legt das Konto an; alle offenen Links für diese Adresse sind danach verbraucht. */
	@Transactional
	public AppUser confirm(String token) {
		Instant now = clock.instant();
		PendingRegistration registration = pending.findByTokenHash(PasswordResetService.hash(token))
				.filter(candidate -> now.isBefore(candidate.getExpiresAt()))
				.orElseThrow(InvalidLinkException::new);
		if (users.existsByEmail(registration.getEmail())) {
			throw new EmailAlreadyRegisteredException();
		}
		if (invitations.isFull()) {
			throw new RegistrationFullException();
		}
		AppUser user = authService.createConfirmed(registration.getEmail(), registration.getPasswordHash());
		pending.deleteByEmail(registration.getEmail());
		return user;
	}

	/** Nicht bestätigte Registrierungen werden nicht länger aufgehoben als nötig */
	@Scheduled(cron = "0 40 4 * * *", zone = "Europe/Berlin")
	@Transactional
	public long purgeExpired() {
		return pending.deleteByExpiresAtBefore(clock.instant());
	}

	private static String text(String link) {
		return """
				Hallo,

				schön, dass du bei quaelmich dabei bist. Bestätige noch deine E-Mail-Adresse, dann ist dein Konto fertig:

				%s

				Der Link gilt 24 Stunden. Wenn du dich nicht registriert hast, ignorier diese Mail einfach –
				dann entsteht kein Konto.

				Quäl dich!
				quaelmich
				""".formatted(link);
	}

	private static String html(String link) {
		return """
				<div style="font-family:Arial,sans-serif;max-width:520px;color:#1b1b1f">
				  <h2 style="margin:0 0 16px">Fast geschafft</h2>
				  <p>Schön, dass du bei quaelmich dabei bist. Bestätige noch deine E-Mail-Adresse, dann ist dein Konto fertig:</p>
				  <p style="margin:24px 0">
				    <a href="%1$s" style="background:#f06bb0;color:#1b1b1f;padding:12px 20px;
				       text-decoration:none;font-weight:bold;display:inline-block">E-Mail bestätigen</a>
				  </p>
				  <p style="font-size:13px;color:#555">Der Link gilt 24 Stunden.<br>
				  Wenn du dich nicht registriert hast, ignorier diese Mail einfach – dann entsteht kein Konto.</p>
				  <p style="font-size:12px;color:#888;word-break:break-all">%1$s</p>
				</div>
				""".formatted(link);
	}

}
