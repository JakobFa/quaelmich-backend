package io.github.jakobfa.webtechproject.auth;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {

	Optional<PendingRegistration> findByTokenHash(String tokenHash);

	void deleteByEmail(String email);

	long deleteByExpiresAtBefore(Instant time);

}
