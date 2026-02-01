package it.epicode.eventcore.dto.responses;

import it.epicode.eventcore.entities.Role;

/**
 * DTO di output per esporre un utente senza dati sensibili (es. password).
 */
public class UserResponse {

    private Long id;
    private String name;
    private String surname;
    private String email;
    private String profileImageUrl;
    private Role role;

    public UserResponse(Long id, String name, String surname, String email, String profileImageUrl, Role role) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.profileImageUrl = profileImageUrl;
        this.role = role;
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public String getSurname() { return surname; }

    public String getEmail() { return email; }

    /**
     * Restituisce l'URL dell'immagine profilo.
     *
     * @return URL immagine profilo
     */
    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public Role getRole() { return role; }
}


