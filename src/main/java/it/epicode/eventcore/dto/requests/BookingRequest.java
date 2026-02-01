package it.epicode.eventcore.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO di input per creare una Booking.
 *
 * <p>Nota di sicurezza (regole d'esame):
 * l'utente NON viene mai passato dal client (niente userId),
 * ma viene ricavato dal JWT (principal / SecurityContext) lato server.
 */
public class BookingRequest {

    /**
     * Identificativo dell'evento da prenotare.
     */
    @NotNull(message = "L'eventId è obbligatorio")
    private Long eventId;

    /**
     * Lista degli item della prenotazione (ticketType + quantità).
     * Deve contenere almeno un elemento.
     */
    @Valid
    @NotEmpty(message = "La lista items non può essere vuota")
    private List<BookingItemRequest> items;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public BookingRequest() {
    }

    /**
     * Restituisce l'id dell'evento.
     *
     * @return eventId
     */
    public Long getEventId() {
        return eventId;
    }

    /**
     * Restituisce la lista items.
     *
     * @return items
     */
    public List<BookingItemRequest> getItems() {
        return items;
    }

    /**
     * Imposta l'id dell'evento.
     *
     * @param eventId id evento
     */
    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    /**
     * Imposta la lista items.
     *
     * @param items lista elementi prenotazione
     */
    public void setItems(List<BookingItemRequest> items) {
        this.items = items;
    }
}

