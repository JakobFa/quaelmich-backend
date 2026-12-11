package io.github.jakobfa.webtechproject.routes;

import java.time.Instant;

import io.github.jakobfa.webtechproject.model.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Eine eigene Runde aus einer GPX-Datei (z. B. aus Komoot). Gespeichert werden nur Name, Länge, Höhenmeter und
 * Untergrund – keine GPS-Punkte, also auch kein Startpunkt. Die Datei liest schon der Browser aus.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class SavedRoute {

	@Id
	@GeneratedValue
	private Long id;

	@ManyToOne(optional = false)
	private AppUser owner;

	@Column(length = 80, nullable = false)
	private String name;

	private int distanceMeters;

	private int elevationGainMeters;

	@Enumerated(EnumType.STRING)
	private RouteSurface surface;

	private Instant createdAt;

}
