package it.epicode.eventcore.dto.responses;

import java.time.LocalDateTime;

/**
 * DTO di output per una Review.
 */
public class ReviewResponse {

    private Long id;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    private Long userId;
    private String userEmail;

    private Long eventId;
    private String eventTitle;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public ReviewResponse() {
    }

    /**
     * Costruttore completo.
     *
     * @param id id review
     * @param rating voto (1-5)
     * @param comment commento opzionale
     * @param createdAt data creazione
     * @param userId id utente
     * @param userEmail email utente
     * @param eventId id evento
     * @param eventTitle titolo evento
     */
    public ReviewResponse(Long id,
                          Integer rating,
                          String comment,
                          LocalDateTime createdAt,
                          Long userId,
                          String userEmail,
                          Long eventId,
                          String eventTitle) {
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.userId = userId;
        this.userEmail = userEmail;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
    }

    public Long getId() {
        return id;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }
}


