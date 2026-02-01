package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO di input per un elemento di prenotazione (BookingItem).
 * Questo DTO viene usato dentro BookingRequest.
 */
public class BookingItemRequest {

    @NotNull(message = "Il ticketTypeId è obbligatorio")
    private Long ticketTypeId;

    @NotNull(message = "La quantità è obbligatoria")
    @Positive(message = "La quantità deve essere positiva")
    private Integer quantity;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public BookingItemRequest() {
    }

    public Long getTicketTypeId() {
        return ticketTypeId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setTicketTypeId(Long ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
