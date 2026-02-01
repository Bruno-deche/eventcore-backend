package it.epicode.eventcore.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity che rappresenta una recensione lasciata da un utente per un evento.
 *
 * <p>L'utente potrà lasciare la recensione solo se ha una prenotazione confermata
 * (questa regola viene applicata nel service, non nell'entity).
 */
@Entity
@Table(name = "reviews")
public class Review {

    /**
     * Identificativo univoco della recensione.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Voto della recensione (1-5).
     */
    @Column(nullable = false)
    private Integer rating;

    /**
     * Commento testuale opzionale.
     */
    @Column(length = 2000)
    private String comment;

    /**
     * Data e ora di creazione della recensione.
     * Valorizzata automaticamente al primo persist.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Utente che ha scritto la recensione.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Evento recensito.
     *
     * <p>Fetch LAZY per evitare caricamenti inutili.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public Review() {
    }

    /**
     * Costruttore completo.
     *
     * @param rating voto 1-5
     * @param comment commento opzionale
     * @param createdAt data/ora creazione
     * @param user autore
     * @param event evento recensito
     */
    public Review(Integer rating, String comment, LocalDateTime createdAt, User user, Event event) {
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.user = user;
        this.event = event;
    }

    /**
     * Fail-safe: evita null e normalizza stringhe.
     */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (rating == null) {
            rating = 1;
        }
        if (comment != null) {
            comment = comment.trim();
        }
    }

    /**
     * Restituisce l'id della review.
     *
     * @return id
     */
    public Long getId() {
        return id;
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
     * Imposta il rating.
     *
     * @param rating voto 1-5
     */
    public void setRating(Integer rating) {
        this.rating = rating;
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
     * Imposta il commento.
     *
     * @param comment testo (max 2000)
     */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /**
     * Restituisce la data di creazione.
     *
     * @return createdAt
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Imposta la data di creazione (in pratica non dovrebbe essere cambiata dopo il persist).
     *
     * @param createdAt data/ora
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Alias compatibilità: getReviewDate() -> createdAt.
     *
     * @return data/ora creazione
     */
    public LocalDateTime getReviewDate() {
        return createdAt;
    }

    /**
     * Alias compatibilità: setReviewDate(...) -> createdAt.
     *
     * @param reviewDate data/ora creazione
     */
    public void setReviewDate(LocalDateTime reviewDate) {
        this.createdAt = reviewDate;
    }

    /**
     * Restituisce l'utente autore.
     *
     * @return user
     */
    public User getUser() {
        return user;
    }

    /**
     * Imposta l'utente autore.
     *
     * @param user autore
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Restituisce l'evento recensito.
     *
     * @return event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Imposta l'evento recensito.
     *
     * @param event evento
     */
    public void setEvent(Event event) {
        this.event = event;
    }
}


