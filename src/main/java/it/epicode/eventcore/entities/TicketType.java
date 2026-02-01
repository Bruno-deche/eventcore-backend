package it.epicode.eventcore.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Entity base astratta che rappresenta un tipo di biglietto per un evento.
 * Implementa una struttura di ereditarietà JPA (Single Table) richiesta dalle regole d'esame.
 *
 * <p>Specializzazioni:</p>
 * <ul>
 *   <li>{@link FreeTicketType} (FREE)</li>
 *   <li>{@link PaidTicketType} (PAID)</li>
 * </ul>
 *
 * <p>Nota API:
 * - Le entity NON devono essere esposte direttamente via JSON (si usano DTO).
 * - @JsonIgnore qui serve come "rete di sicurezza" contro loop / lazy loading involontario.</p>
 */
@Entity
@Table(name = "ticket_types")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "ticket_kind", discriminatorType = DiscriminatorType.STRING)
public abstract class TicketType {

    /**
     * Identificativo univoco del tipo di biglietto.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome del tipo di biglietto (es. STANDARD, VIP).
     */
    @Column(nullable = false)
    private String name;

    /**
     * Prezzo del biglietto.
     * Per i ticket FREE verrà forzato a 0 (service + fail-safe in FreeTicketType).
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * Quantità totale di biglietti disponibili per questo tipo.
     */
    @Column(nullable = false)
    private Integer quantityAvailable = 0;

    /**
     * Evento a cui appartiene questo tipo di biglietto.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     * <p>@JsonIgnore per evitare loop/serializzazioni accidentali.</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    /**
     * Righe di prenotazione associate a questo tipo di biglietto.
     *
     * <p>Non viene esposta via API (DTO) e può generare loop/carichi inutili.</p>
     */
    @JsonIgnore
    @OneToMany(mappedBy = "ticketType", fetch = FetchType.LAZY)
    private List<BookingItem> bookingItems;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    protected TicketType() {
    }

    /**
     * Costruttore comune (usato dalle sottoclassi).
     *
     * @param name nome ticket
     * @param price prezzo ticket
     * @param quantityAvailable disponibilità
     * @param event evento
     */
    protected TicketType(String name, BigDecimal price, Integer quantityAvailable, Event event) {
        this.name = name;
        this.price = price;
        this.quantityAvailable = quantityAvailable;
        this.event = event;
    }

    /**
     * Fail-safe: evita null e valori incoerenti lato DB.
     */
    @PrePersist
    @PreUpdate
    public void prePersistUpdate() {

        if (price == null) {
            price = BigDecimal.ZERO;
        }

        if (quantityAvailable == null || quantityAvailable < 0) {
            quantityAvailable = 0;
        }

        if (name != null) {
            name = name.trim();
            if (name.isBlank()) {
                name = "TICKET";
            }
        }
    }

    /**
     * @return id ticket type
     */
    public Long getId() {
        return id;
    }

    /**
     * @return nome ticket
     */
    public String getName() {
        return name;
    }

    /**
     * @param name nome ticket
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return prezzo ticket
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * @param price prezzo ticket
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * @return quantità disponibile
     */
    public Integer getQuantityAvailable() {
        return quantityAvailable;
    }

    /**
     * @param quantityAvailable quantità disponibile
     */
    public void setQuantityAvailable(Integer quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    /**
     * @return evento associato
     */
    public Event getEvent() {
        return event;
    }

    /**
     * @param event evento associato
     */
    public void setEvent(Event event) {
        this.event = event;
    }

    /**
     * @return lista booking items associati
     */
    public List<BookingItem> getBookingItems() {
        return bookingItems;
    }

    /**
     * @param bookingItems booking items associati
     */
    public void setBookingItems(List<BookingItem> bookingItems) {
        this.bookingItems = bookingItems;
    }
}



