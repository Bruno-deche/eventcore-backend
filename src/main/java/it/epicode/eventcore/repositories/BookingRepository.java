package it.epicode.eventcore.repositories;

import it.epicode.eventcore.dto.responses.EventBookingStatsResponse;
import it.epicode.eventcore.entities.Booking;
import it.epicode.eventcore.entities.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository per l'entità Booking.
 *
 * <p>Include query con JOIN FETCH per evitare LazyInitializationException
 * quando si serializzano items/ticketType/user/event.</p>
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Recupera tutte le booking con items + ticketType + user + event (JOIN FETCH).
     *
     * @return lista booking completa
     */
    @Query("""
            SELECT DISTINCT b
            FROM Booking b
            LEFT JOIN FETCH b.items bi
            LEFT JOIN FETCH bi.ticketType tt
            LEFT JOIN FETCH b.user u
            LEFT JOIN FETCH b.event e
            """)
    List<Booking> findAllWithItems();

    /**
     * Recupera una booking per id con items + ticketType + user + event (JOIN FETCH).
     *
     * @param id id booking
     * @return booking completa
     */
    @Query("""
            SELECT b
            FROM Booking b
            LEFT JOIN FETCH b.items bi
            LEFT JOIN FETCH bi.ticketType tt
            LEFT JOIN FETCH b.user u
            LEFT JOIN FETCH b.event e
            WHERE b.id = :id
            """)
    Optional<Booking> findByIdWithItems(@Param("id") Long id);

    /**
     * Recupera tutte le booking di un utente con items + ticketType + user + event (JOIN FETCH).
     *
     * @param userId id utente
     * @return lista booking dell'utente
     */
    @Query("""
            SELECT DISTINCT b
            FROM Booking b
            LEFT JOIN FETCH b.items bi
            LEFT JOIN FETCH bi.ticketType tt
            LEFT JOIN FETCH b.user u
            LEFT JOIN FETCH b.event e
            WHERE u.id = :userId
            ORDER BY b.bookingDate DESC
            """)
    List<Booking> findByUserIdWithItems(@Param("userId") Long userId);

    /**
     * Regola review: esiste almeno una booking per user+event con stato specifico?
     *
     * @param userId id utente
     * @param eventId id evento
     * @param status stato booking
     * @return true se esiste
     */
    boolean existsByUserIdAndEventIdAndStatus(Long userId, Long eventId, BookingStatus status);

    /**
     * Statistica: numero di prenotazioni CONFIRMED per evento (ordinato desc).
     *
     * @return lista statistiche
     */
    @Query("""
            SELECT new it.epicode.eventcore.dto.responses.EventBookingStatsResponse(
                b.event.id,
                b.event.title,
                COUNT(b.id)
            )
            FROM Booking b
            WHERE b.status = it.epicode.eventcore.entities.BookingStatus.CONFIRMED
            GROUP BY b.event.id, b.event.title
            ORDER BY COUNT(b.id) DESC
            """)
    List<EventBookingStatsResponse> getConfirmedBookingsStatsByEvent();

    /**
     * Stripe: recupera una booking tramite stripeSessionId.
     *
     * <p>ATTENZIONE: questo metodo compila solo se nella entity Booking
     * esiste il campo "stripeSessionId".</p>
     *
     * @param stripeSessionId id sessione Stripe
     * @return booking
     */
    Optional<Booking> findByStripeSessionId(String stripeSessionId);
}








