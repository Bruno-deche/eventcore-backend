package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository per la gestione degli eventi.
 *
 * Step 6:
 * - Query avanzata con filtri opzionali
 * - Paginazione e ordinamento (Pageable)
 * - Compatibile con PostgreSQL
 */
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Ritorna tutti gli eventi creati da un determinato organizer.
     *
     * @param organizerId id dell'utente organizer
     * @return lista di eventi
     */
    List<Event> findByOrganizerId(Long organizerId);

    /**
     * Step 6 - Ricerca avanzata eventi con filtri opzionali.
     * Tutti i parametri sono opzionali: se null o vuoti vengono ignorati.
     *
     * @param title titolo (contains, case-insensitive)
     * @param categoryId id categoria
     * @param city città location (match esatto case-insensitive)
     * @param startFrom data/ora inizio minima
     * @param startTo data/ora inizio massima
     * @param pageable paginazione e ordinamento
     * @return pagina di Event
     */
    @Query("""
            SELECT e
            FROM Event e
            LEFT JOIN e.location l
            LEFT JOIN e.category c
            WHERE (:title IS NULL OR :title = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:categoryId IS NULL OR (c IS NOT NULL AND c.id = :categoryId))
              AND (:city IS NULL OR :city = '' OR (l IS NOT NULL AND LOWER(l.city) = LOWER(:city)))
              AND (:startFrom IS NULL OR e.startDate >= :startFrom)
              AND (:startTo IS NULL OR e.startDate <= :startTo)
            """)
    Page<Event> searchEvents(@Param("title") String title,
                             @Param("categoryId") Long categoryId,
                             @Param("city") String city,
                             @Param("startFrom") LocalDateTime startFrom,
                             @Param("startTo") LocalDateTime startTo,
                             Pageable pageable);
}






