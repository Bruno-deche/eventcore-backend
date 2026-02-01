package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO di input per creare una Review.
 *
 * <p>Nota di sicurezza (regole d'esame):
 * l'utente NON viene mai passato dal client (niente userId),
 * ma viene ricavato dal JWT (principal / SecurityContext) lato server.
 *
 * <p>Ulteriore regola di business:
 * la review può essere creata solo se l'utente ha almeno una booking
 * CONFERMATA per l'evento.
 */
public class ReviewRequest {

    /**
     * Identificativo dell'evento recensito.
     */
    @NotNull(message = "L'eventId è obbligatorio")
    private Long eventId;

    /**
     * Valutazione dell'evento (da 1 a 5).
     */
    @NotNull(message = "Il rating è obbligatorio")
    @Min(value = 1, message = "Il rating minimo è 1")
    @Max(value = 5, message = "Il rating massimo è 5")
    private Integer rating;

    /**
     * Commento opzionale della recensione.
     */
    @Size(max = 2000, message = "Il commento può avere massimo 2000 caratteri")
    private String comment;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public ReviewRequest() {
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
     * Restituisce il rating.
     *
     * @return rating
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * Restituisce il commento.
     *
     * @return comment
     */
    public String getComment() {
        return comment;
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
     * Imposta il rating.
     *
     * @param rating valutazione (1-5)
     */
    public void setRating(Integer rating) {
        this.rating = rating;
    }

    /**
     * Imposta il commento.
     *
     * @param comment testo della recensione
     */
    public void setComment(String comment) {
        this.comment = comment;
    }
}

