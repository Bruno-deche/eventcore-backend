package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository per l'entità User.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Trova un utente tramite email (univoca).
     *
     * @param email email utente
     * @return Optional User
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica se esiste già un utente con una certa email.
     *
     * @param email email
     * @return true se esiste
     */
    boolean existsByEmail(String email);
}




