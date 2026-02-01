package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO di richiesta per creare/aggiornare un evento.
 *
 * ⚠️ Best practice SECURITY:
 * - l'organizer NON viene mai passato dal client
 * - viene ricavato esclusivamente dal JWT
 */
public class EventRequest {

    @NotBlank(message = "Titolo obbligatorio")
    @Size(max = 120, message = "Il titolo può avere al massimo 120 caratteri")
    private String title;

    @NotBlank(message = "Descrizione obbligatoria")
    @Size(max = 3000, message = "La descrizione può avere al massimo 3000 caratteri")
    private String description;

    @NotNull(message = "Data/ora di inizio obbligatoria")
    private LocalDateTime startDate;

    @NotNull(message = "Data/ora di fine obbligatoria")
    private LocalDateTime endDate;

    @NotNull(message = "locationId obbligatorio")
    private Long locationId;

    @NotNull(message = "categoryId obbligatorio")
    private Long categoryId;

    /** Costruttore vuoto richiesto da Jackson */
    public EventRequest() {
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

    public Long getLocationId() {
        return locationId;
    }

    public Long getCategoryId() {
        return categoryId;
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

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}





