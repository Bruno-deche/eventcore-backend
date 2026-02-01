package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO di input per creare/aggiornare un TicketType.
 */
public class TicketTypeRequest {

    /**
     * Tipo ticket: FREE o PAID.
     */
    @NotBlank(message = "Il tipo di ticket è obbligatorio (FREE o PAID)")
    private String kind;

    @NotBlank(message = "Il nome del ticket è obbligatorio")
    @Size(max = 80, message = "Il nome può avere massimo 80 caratteri")
    private String name;

    @NotNull(message = "Il prezzo è obbligatorio")
    @PositiveOrZero(message = "Il prezzo non può essere negativo")
    private BigDecimal price;

    /**
     * Fee opzionale (usata solo per PAID).
     */
    private BigDecimal serviceFee;

    @NotNull(message = "La quantità disponibile è obbligatoria")
    @PositiveOrZero(message = "La quantità disponibile non può essere negativa")
    private Integer quantityAvailable;

    @NotNull(message = "L'eventId è obbligatorio")
    private Long eventId;

    public TicketTypeRequest() {
    }

    public String getKind() {
        return kind;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getServiceFee() {
        return serviceFee;
    }

    public Integer getQuantityAvailable() {
        return quantityAvailable;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setServiceFee(BigDecimal serviceFee) {
        this.serviceFee = serviceFee;
    }

    public void setQuantityAvailable(Integer quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}

