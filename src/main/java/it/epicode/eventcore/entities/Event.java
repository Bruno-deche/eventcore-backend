package it.epicode.eventcore.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity che rappresenta un evento organizzato e pubblicato nel sistema.
 *
 * <p>Nota "da consegna": le entity NON devono essere esposte direttamente via JSON perché l'API espone DTO.
 * @JsonIgnore qui è una "rete di sicurezza" contro loop / lazy loading involontario.</p>
 */
@Entity
@Table(name = "events")
public class Event {

    /**
     * Identificativo univoco dell'evento.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Titolo dell'evento.
     */
    @Column(nullable = false)
    private String title;

    /**
     * Descrizione dell'evento.
     */
    @Column(length = 3000)
    private String description;

    /**
     * Data e ora di inizio evento.
     */
    @Column(nullable = false)
    private LocalDateTime startDate;

    /**
     * Data e ora di fine evento.
     */
    @Column(nullable = false)
    private LocalDateTime endDate;

    /**
     * Data e ora di creazione dell'evento nel sistema.
     * Valorizzata automaticamente al primo persist.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Utente che ha creato l'evento (ORGANIZER o ADMIN).
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;

    /**
     * Location in cui si svolge l'evento.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    /**
     * Categoria dell'evento.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * Tipologie di biglietto disponibili per l'evento.
     *
     * <p>Gestite con cascade/orphanRemoval perché i TicketType sono parte integrante dell'evento.</p>
     */
    @JsonIgnore
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TicketType> ticketTypes = new ArrayList<>();

    /**
     * Prenotazioni effettuate per l'evento.
     *
     * <p>Non usare cascade: le Booking hanno vita propria e regole di business dedicate.</p>
     */
    @JsonIgnore
    @OneToMany(mappedBy = "event", fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    /**
     * Recensioni lasciate sull'evento.
     *
     * <p>Non usare cascade: le Review hanno ownership e regole dedicate.</p>
     */
    @JsonIgnore
    @OneToMany(mappedBy = "event", fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public Event() {
    }

    /**
     * Hook JPA: prima del persist, assicura createdAt valorizzato e normalizza campi base.
     */
    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        normalize();
    }

    /**
     * Hook JPA: prima dell'update, normalizza campi base.
     */
    @PreUpdate
    public void onUpdate() {
        normalize();
    }

    /**
     * Normalizzazione minima "defense in depth".
     */
    private void normalize() {
        if (this.title != null) {
            this.title = this.title.trim();
            if (this.title.isBlank()) {
                this.title = "EVENT";
            }
        }
        if (this.description != null) {
            this.description = this.description.trim();
        }
    }

    /**
     * Costruttore completo.
     */
    public Event(String title,
                 String description,
                 LocalDateTime startDate,
                 LocalDateTime endDate,
                 LocalDateTime createdAt,
                 User organizer,
                 Location location,
                 Category category) {
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = createdAt;
        this.organizer = organizer;
        this.location = location;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Setter lasciato per compatibilità, ma in pratica createdAt non dovrebbe essere cambiato dopo la creazione.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getOrganizer() {
        return organizer;
    }

    public void setOrganizer(User organizer) {
        this.organizer = organizer;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public List<TicketType> getTicketTypes() {
        return ticketTypes;
    }

    public void setTicketTypes(List<TicketType> ticketTypes) {
        this.ticketTypes = (ticketTypes == null) ? new ArrayList<>() : ticketTypes;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = (bookings == null) ? new ArrayList<>() : bookings;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = (reviews == null) ? new ArrayList<>() : reviews;
    }
}




