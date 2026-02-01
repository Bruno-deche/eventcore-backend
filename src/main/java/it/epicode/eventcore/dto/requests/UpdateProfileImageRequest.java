package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO di input per aggiornare l'immagine profilo dell'utente autenticato.
 * <p>
 * Nota: per mantenere il backend semplice e concentrato sulle logiche core,
 * l'immagine è gestita come URL (non come upload binario).
 * </p>
 */
public class UpdateProfileImageRequest {

    /**
     * URL dell'immagine profilo.
     */
    @NotBlank(message = "Il profileImageUrl è obbligatorio")
    @Size(max = 500, message = "Il profileImageUrl può avere massimo 500 caratteri")
    private String profileImageUrl;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public UpdateProfileImageRequest() {
    }

    /**
     * Restituisce l'URL dell'immagine profilo.
     *
     * @return URL immagine profilo
     */
    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    /**
     * Imposta l'URL dell'immagine profilo.
     *
     * @param profileImageUrl URL immagine profilo
     */
    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
