package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository per la gestione dei TicketType.
 */
public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {

    /**
     * Recupera tutti i ticket type associati a un evento.
     */
    List<TicketType> findByEvent_Id(Long eventId);

    /**
     * Recupera i ticket type di un evento facendo fetch dell'evento,
     * utile con open-in-view=false per evitare LazyInitializationException
     * durante il mapping a DTO.
     *
     * @param eventId id evento
     * @return lista ticket types
     */
    @Query("""
           SELECT t
           FROM TicketType t
           JOIN FETCH t.event e
           WHERE e.id = :eventId
           """)
    List<TicketType> findByEventIdFetchEvent(@Param("eventId") Long eventId);
}


