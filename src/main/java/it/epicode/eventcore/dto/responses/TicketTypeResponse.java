package it.epicode.eventcore.dto.responses;

import java.math.BigDecimal;

/**
 * DTO di output per TicketType.
 */
public class TicketTypeResponse {

    private Long id;
    private String kind;
    private String name;
    private BigDecimal price;
    private BigDecimal serviceFee;
    private Integer quantityAvailable;
    private Long eventId;

    public TicketTypeResponse(Long id, String kind, String name, BigDecimal price, BigDecimal serviceFee, Integer quantityAvailable, Long eventId) {
        this.id = id;
        this.kind = kind;
        this.name = name;
        this.price = price;
        this.serviceFee = serviceFee;
        this.quantityAvailable = quantityAvailable;
        this.eventId = eventId;
    }

    public Long getId() {
        return id;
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
}

