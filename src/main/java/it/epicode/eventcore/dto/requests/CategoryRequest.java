package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO di input per creare/aggiornare una Category.
 */
public class CategoryRequest {

    @NotBlank(message = "Il nome della categoria è obbligatorio")
    @Size(max = 80, message = "Il nome può avere massimo 80 caratteri")
    private String name;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public CategoryRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
