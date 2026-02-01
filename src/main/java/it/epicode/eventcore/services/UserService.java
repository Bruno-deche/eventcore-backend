package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.UpdateProfileImageRequest;
import it.epicode.eventcore.dto.requests.UserRequest;
import it.epicode.eventcore.dto.responses.UserResponse;
import it.epicode.eventcore.entities.Role;
import it.epicode.eventcore.entities.User;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service per la gestione degli utenti.
 * Contiene la logica di business e il mapping Entity <-> DTO.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    /**
     * Costruttore con Dependency Injection.
     *
     * @param userRepository repository utenti
     * @param passwordEncoder encoder password (bcrypt)
     * @param authService service per recuperare l'utente autenticato
     */
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthService authService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    /**
     * Ritorna tutti gli utenti.
     *
     * @return lista di UserResponse
     */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Ritorna un utente per id.
     *
     * @param id id utente
     * @return UserResponse
     */
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("User con id " + id + " non trovato"));
        return toResponse(user);
    }

    /**
     * Ritorna il profilo dell'utente autenticato.
     *
     * <p>
     * Endpoint tipico: GET /users/me
     * </p>
     *
     * @return UserResponse dell'utente autenticato
     */
    public UserResponse getMyProfile() {
        User user = authService.getAuthenticatedUser();
        return toResponse(user);
    }

    /**
     * Crea un nuovo utente.
     *
     * <p>
     * Defense in depth:
     * - se NON sei ADMIN -> ruolo forzato a USER
     * - se sei ADMIN -> puoi assegnare il ruolo da payload (default USER)
     * </p>
     *
     * @param request payload
     * @return UserResponse creata
     */
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email già in uso: " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setEmail(request.getEmail());

        // Password sempre hashata
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // ✅ RUOLO: ADMIN può assegnare, gli altri no
        user.setRole(sanitizeRoleForCreate(request.getRole()));

        // createdAt NOT NULL (ridondante ma sicuro)
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    /**
     * Aggiorna un utente esistente.
     *
     * <p>
     * Defense in depth:
     * - se NON sei ADMIN -> ignora il role nel payload
     * - se sei ADMIN -> puoi cambiare il ruolo
     * - blocco anti lock-out: un ADMIN non può auto-declassarsi
     * </p>
     *
     * @param id id utente
     * @param request payload
     * @return UserResponse aggiornata
     */
    public UserResponse updateUser(Long id, UserRequest request) {

        User existing = userRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("User con id " + id + " non trovato"));

        if (!existing.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email già in uso: " + request.getEmail());
        }

        existing.setName(request.getName());
        existing.setSurname(request.getSurname());
        existing.setEmail(request.getEmail());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // ✅ RUOLO: modificabile solo da ADMIN (con blocco anti lock-out)
        existing.setRole(sanitizeRoleForUpdate(existing, request.getRole()));

        User saved = userRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Elimina un utente.
     *
     * @param id id utente
     */
    public void deleteUser(Long id) {
        User existing = userRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("User con id " + id + " non trovato"));
        userRepository.delete(existing);
    }

    /**
     * Aggiorna l'immagine profilo dell'utente autenticato.
     *
     * @param request payload con profileImageUrl
     * @return UserResponse aggiornata
     */
    public UserResponse updateMyProfileImage(UpdateProfileImageRequest request) {

        if (request.getProfileImageUrl() == null || request.getProfileImageUrl().isBlank()) {
            throw new BadRequestException("profileImageUrl è obbligatorio");
        }

        User user = authService.getAuthenticatedUser();
        user.setProfileImageUrl(request.getProfileImageUrl());

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    /**
     * Sanitizza il ruolo in fase di creazione.
     *
     * @param requestedRole ruolo richiesto nel payload
     * @return ruolo effettivo assegnato
     */
    private Role sanitizeRoleForCreate(Role requestedRole) {
        if (!isAdminContext()) {
            return Role.USER;
        }
        return requestedRole != null ? requestedRole : Role.USER;
    }

    /**
     * Sanitizza il ruolo in fase di update.
     *
     * @param targetUser utente che stiamo aggiornando
     * @param requestedRole ruolo richiesto nel payload
     * @return ruolo effettivo dopo update
     */
    private Role sanitizeRoleForUpdate(User targetUser, Role requestedRole) {
        if (!isAdminContext() || requestedRole == null) {
            return targetUser.getRole();
        }

        User authenticated = safeGetAuthenticatedUser();
        if (authenticated != null
                && authenticated.getId() != null
                && authenticated.getId().equals(targetUser.getId())
                && requestedRole != Role.ADMIN) {
            throw new BadRequestException("Un ADMIN non può auto-declassarsi");
        }

        return requestedRole;
    }

    /**
     * Verifica se la richiesta corrente è in contesto ADMIN.
     *
     * @return true se l'utente autenticato è ADMIN
     */
    private boolean isAdminContext() {
        User authenticated = safeGetAuthenticatedUser();
        return authenticated != null && authenticated.getRole() == Role.ADMIN;
    }

    /**
     * Recupera l'utente autenticato in modo sicuro.
     *
     * @return User autenticato oppure null se non disponibile
     */
    private User safeGetAuthenticatedUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return null;
            }
            return authService.getAuthenticatedUser();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Mapping Entity -> Response.
     *
     * @param user entity
     * @return UserResponse
     */
    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                user.getProfileImageUrl(),
                user.getRole()
        );
    }
}




