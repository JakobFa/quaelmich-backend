package io.github.jakobfa.webtechproject.auth;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Eine Registrierung, deren E-Mail-Adresse noch nicht bestätigt ist. Ein Konto entsteht erst mit dem Link aus der
 * Mail. Vom Token wird nur der SHA-256-Hash gespeichert, vom Passwort nur der BCrypt-Hash.
 * Für eine Adresse kann es mehrere geben: Jeder Link gehört zu dem Passwort, mit dem er angefordert wurde.
 */
@Entity
@Getter
@NoArgsConstructor
public class PendingRegistration {

	@Id
	@GeneratedValue
	private Long id;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String passwordHash;

	@Column(nullable = false, unique = true, length = 64)
	private String tokenHash;

	@Column(nullable = false)
	private Instant expiresAt;

	public PendingRegistration(String email, String passwordHash, String tokenHash, Instant expiresAt) {
		this.email = email;
		this.passwordHash = passwordHash;
		this.tokenHash = tokenHash;
		this.expiresAt = expiresAt;
	}

}
