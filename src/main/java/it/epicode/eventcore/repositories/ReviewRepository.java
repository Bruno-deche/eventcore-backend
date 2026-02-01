package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository per l'entità Review.
 *
 * <p>
 * Espone metodi per:
 * - controllo duplicati (una review per user + event)
 * - recupero review per evento
 * - recupero review per utente
 * </p>
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Verifica se esiste già una review per una coppia user + event.
     *
     * @param userId id utente
     * @param eventId id evento
     * @return true se esiste già una review
     */
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    /**
     * Recupera tutte le review associate a un evento.
     *
     * @param eventId id evento
     * @return lista review dell'evento
     */
    List<Review> findByEventId(Long eventId);

    /**
     * Recupera tutte le review associate a un evento ordinate per data (più recenti prima).
     * Metodo opzionale ma utile per API "da prodotto reale".
     *
     * @param eventId id evento
     * @return lista review ordinate
     */
    List<Review> findByEventIdOrderByCreatedAtDesc(Long eventId);

    /**
     * Recupera tutte le review scritte da un utente.
     *
     * @param userId id utente
     * @return lista review dell'utente
     */
    List<Review> findByUserId(Long userId);

    /**
     * Recupera tutte le review scritte da un utente ordinate per data (più recenti prima).
     *
     * @param userId id utente
     * @return lista review ordinate
     */
    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);
}



