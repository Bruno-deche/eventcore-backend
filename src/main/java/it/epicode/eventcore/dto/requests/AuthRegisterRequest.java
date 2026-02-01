package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO di input per registrazione utente.
 * Il ruolo NON viene scelto dal client per evitare privilege escalation.
 */
public class AuthRegisterRequest {

    @NotBlank(message = "Nome obbligatorio")
    private String name;

    @NotBlank(message = "Cognome obbligatorio")
    private String surname;

    @NotBlank(message = "Email obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;

    @NotBlank(message = "Password obbligatoria")
    private String password;

    public AuthRegisterRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}


