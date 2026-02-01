package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.Location;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la gestione delle Location.
 */
public interface LocationRepository extends JpaRepository<Location, Long> {
}
