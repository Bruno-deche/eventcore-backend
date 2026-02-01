package it.epicode.eventcore.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Entity che rappresenta una riga di prenotazione.
 * Ogni riga collega una Booking ad un TicketType e contiene la quantità acquistata
 * e il prezzo unitario "fotografato" al momento della prenotazione.
 */
@Entity
@Table(name = "booking_items")
public class BookingItem {

    /**
     * Identificativo univoco della riga di prenotazione.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Prenotazione a cui appartiene questa riga.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     *
     * <p>Ignorata in JSON per evitare loop (Booking -> items -> BookingItem -> booking ...).</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * Tipo di biglietto associato a questa riga.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     * <p>Ignoriamo campi pesanti/ricorsivi in JSON (event, bookingItems).</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    @JsonIgnoreProperties({"event", "bookingItems"})
    private TicketType ticketType;

    /**
     * Quantità di biglietti per questo tipo.
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Prezzo unitario al momento della prenotazione.
     * Serve per mantenere lo storico anche se in futuro cambia il prezzo del TicketType.
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public BookingItem() {
    }

    /**
     * Costruttore completo.
     *
     * @param booking booking
     * @param ticketType ticket type
     * @param quantity quantità
     * @param unitPrice prezzo unitario
     */
    public BookingItem(Booking booking, TicketType ticketType, Integer quantity, BigDecimal unitPrice) {
        this.booking = booking;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /**
     * Fail-safe: evita null in fase di persistenza se il service/DTO ha bug.
     */
    @PrePersist
    public void prePersist() {
        normalize();
    }

    /**
     * Fail-safe anche in update.
     */
    @PreUpdate
    public void preUpdate() {
        normalize();
    }

    private void normalize() {
        if (quantity == null || quantity <= 0) {
            quantity = 1;
        }
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public TicketType getTicketType() {
        return ticketType;
    }

    public void setTicketType(TicketType ticketType) {
        this.ticketType = ticketType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}


