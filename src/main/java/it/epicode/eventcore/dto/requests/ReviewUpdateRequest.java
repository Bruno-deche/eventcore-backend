package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * DTO di input per aggiornare una Review.
 *
 * <p>Nota d'esame:
 * - NON contiene userId (l'utente viene preso dal JWT)
 * - NON contiene eventId (l'evento della review non si cambia)
 */
public class ReviewUpdateRequest {

    @Min(value = 1, message = "Il rating minimo è 1")
    @Max(value = 5, message = "Il rating massimo è 5")
    private Integer rating;

    @Size(max = 2000, message = "Il commento può avere massimo 2000 caratteri")
    private String comment;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public ReviewUpdateRequest() {
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    /**
     * Validazione logica (business) usata nel Service:
     * almeno uno tra rating e comment deve essere presente.
     *
     * @return true se almeno un campo è valorizzato
     */
    public boolean hasAtLeastOneField() {
        return rating != null || (comment != null && !comment.isBlank());
    }
}


