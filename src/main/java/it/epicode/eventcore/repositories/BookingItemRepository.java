package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la gestione delle BookingItem.
 */
public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
}
