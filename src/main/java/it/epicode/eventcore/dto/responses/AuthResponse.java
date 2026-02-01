package it.epicode.eventcore.dto.responses;

/**
 * DTO di output per autenticazione.
 * Contiene il token JWT e le informazioni essenziali dell'utente autenticato.
 */
public class AuthResponse {

    /**
     * Token JWT da usare nell'header Authorization: Bearer <token>
     */
    private String token;

    /**
     * Email dell'utente autenticato.
     */
    private String email;

    /**
     * Ruolo assegnato all'utente (USER, ORGANIZER, ADMIN).
     */
    private String role;

    public AuthResponse() {
    }

    /**
     * Costruttore completo.
     *
     * @param token token JWT
     * @param email email utente
     * @param role  ruolo utente
     */
    public AuthResponse(String token, String email, String role) {
        this.token = token;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}


