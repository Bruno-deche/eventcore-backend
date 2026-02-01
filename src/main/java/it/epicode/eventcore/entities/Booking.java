package it.epicode.eventcore.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity che rappresenta una prenotazione effettuata da un utente (USER)
 * per un determinato evento.
 *
 * <p>La prenotazione contiene una o più righe (BookingItem) riferite ai TicketType.</p>
 *
 * <p>Supporta l'integrazione con Stripe per la gestione dei pagamenti.</p>
 */
@Entity
@Table(name = "bookings")
public class Booking {

    /**
     * Identificativo univoco della prenotazione.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Data e ora di creazione della prenotazione.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime bookingDate;

    /**
     * Stato della prenotazione.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    /**
     * Prezzo totale della prenotazione (calcolato lato server).
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice = BigDecimal.ZERO;

    /**
     * Utente che ha effettuato la prenotazione.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "createdEvents", "bookings", "reviews"})
    private User user;

    /**
     * Evento a cui si riferisce la prenotazione.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    @JsonIgnoreProperties({"ticketTypes", "bookings", "reviews"})
    private Event event;

    /**
     * Righe della prenotazione (es. 2 STANDARD + 1 VIP).
     *
     * <p>cascade + orphanRemoval: se elimino/modifico una booking, gestisco anche gli items.</p>
     *
     * <p>Non esposta in JSON: l'API usa DTO.</p>
     */
    @JsonIgnore
    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<BookingItem> items = new ArrayList<>();

    /**
     * ID della Checkout Session Stripe associata alla prenotazione.
     * Serve per collegare il pagamento Stripe alla booking.
     */
    @Column(name = "stripe_session_id", unique = true, length = 255)
    private String stripeSessionId;

    /**
     * Indica se il pagamento Stripe è stato completato con successo.
     */
    @Column(name = "payment_paid", nullable = false)
    private boolean paymentPaid = false;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public Booking() {
    }

    /**
     * Costruttore completo.
     *
     * @param bookingDate data/ora prenotazione
     * @param status stato iniziale
     * @param totalPrice totale
     * @param user utente
     * @param event evento
     */
    public Booking(LocalDateTime bookingDate, BookingStatus status, BigDecimal totalPrice, User user, Event event) {
        this.bookingDate = bookingDate;
        this.status = status;
        this.totalPrice = totalPrice;
        this.user = user;
        this.event = event;
    }

    /**
     * Fail-safe: garantisce campi base valorizzati e normalizzati.
     */
    @PrePersist
    public void prePersist() {
        if (bookingDate == null) {
            bookingDate = LocalDateTime.now();
        }
        normalize();
    }

    /**
     * Normalizzazione in update (difesa in profondità).
     */
    @PreUpdate
    public void preUpdate() {
        normalize();
    }

    /**
     * Normalizzazione minima dei campi.
     */
    private void normalize() {
        if (totalPrice == null) {
            totalPrice = BigDecimal.ZERO;
        }
        if (stripeSessionId != null) {
            stripeSessionId = stripeSessionId.trim();
        }
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public List<BookingItem> getItems() {
        return items;
    }

    /**
     * Imposta gli items mantenendo la relazione bidirezionale.
     *
     * @param items lista items
     */
    public void setItems(List<BookingItem> items) {
        this.items.clear();
        if (items != null) {
            for (BookingItem item : items) {
                addItem(item);
            }
        }
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public boolean isPaymentPaid() {
        return paymentPaid;
    }

    public void setPaymentPaid(boolean paymentPaid) {
        this.paymentPaid = paymentPaid;
    }

    /**
     * Aggiunge una riga alla prenotazione mantenendo la relazione bidirezionale.
     *
     * @param item booking item da aggiungere
     */
    public void addItem(BookingItem item) {
        if (item == null) return;
        this.items.add(item);
        item.setBooking(this);
    }

    /**
     * Rimuove una riga dalla prenotazione mantenendo la relazione bidirezionale.
     *
     * @param item booking item da rimuovere
     */
    public void removeItem(BookingItem item) {
        if (item == null) return;
        this.items.remove(item);
        item.setBooking(null);
    }
}





