package it.epicode.eventcore.dto.responses;

import java.time.LocalDateTime;

/**
 * DTO di risposta per un evento.
 * Espone anche gli id delle relazioni (organizer/location/category)
 * e alcuni campi descrittivi utili.
 */
public class EventResponse {

    private Long id;
    private String title;
    private String description;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;

    private Long organizerId;

    private Long locationId;
    private String locationName;
    private String locationCity;

    private Long categoryId;
    private String categoryName;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public EventResponse() {
    }

    /**
     * Costruttore completo.
     *
     * @param id id evento
     * @param title titolo
     * @param description descrizione
     * @param startDate data/ora inizio
     * @param endDate data/ora fine
     * @param createdAt data/ora creazione
     * @param organizerId id organizzatore
     * @param locationId id location
     * @param locationName nome location
     * @param locationCity città location
     * @param categoryId id categoria
     * @param categoryName nome categoria
     */
    public EventResponse(Long id,
                         String title,
                         String description,
                         LocalDateTime startDate,
                         LocalDateTime endDate,
                         LocalDateTime createdAt,
                         Long organizerId,
                         Long locationId,
                         String locationName,
                         String locationCity,
                         Long categoryId,
                         String categoryName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = createdAt;
        this.organizerId = organizerId;
        this.locationId = locationId;
        this.locationName = locationName;
        this.locationCity = locationCity;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    /**
     * Costruttore per projection JPQL (Step 6 - query avanzate).
     * Utile quando una query usa "SELECT new it.epicode.eventcore.dto.responses.EventResponse(...)"
     * per evitare di caricare l'entità completa.
     *
     * @param id id evento
     * @param title titolo evento
     * @param startDate data/ora inizio evento
     * @param locationCity città della location
     * @param categoryName nome della categoria
     */
    public EventResponse(Long id,
                         String title,
                         LocalDateTime startDate,
                         String locationCity,
                         String categoryName) {
        this.id = id;
        this.title = title;
        this.startDate = startDate;
        this.locationCity = locationCity;
        this.categoryName = categoryName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public Long getLocationId() {
        return locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public String getLocationCity() {
        return locationCity;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public void setLocationCity(String locationCity) {
        this.locationCity = locationCity;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}


