package io.github.jakobfa.webtechproject.routes;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedRouteRepository extends JpaRepository<SavedRoute, Long> {

	List<SavedRoute> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

	Optional<SavedRoute> findByIdAndOwnerId(Long id, Long ownerId);

	long countByOwnerId(Long ownerId);

}
