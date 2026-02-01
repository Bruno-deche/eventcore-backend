package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.AuthLoginRequest;
import it.epicode.eventcore.dto.requests.AuthRegisterRequest;
import it.epicode.eventcore.dto.responses.AuthResponse;
import it.epicode.eventcore.entities.Role;
import it.epicode.eventcore.entities.User;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.UnauthorizedException;
import it.epicode.eventcore.repositories.UserRepository;
import it.epicode.eventcore.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service che gestisce registrazione e login, generando JWT.
 * La registrazione pubblica assegna sempre Role.USER per evitare privilege escalation.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Costruttore con dependency injection.
     *
     * @param userRepository        repository utenti
     * @param passwordEncoder       encoder password
     * @param authenticationManager authentication manager
     * @param jwtService            service JWT
     */
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Registra un nuovo utente salvandolo in DB con password hashata.
     * Controlla che l'email non sia già presente.
     * Il ruolo viene assegnato dal backend (Role.USER) per evitare escalation di privilegi.
     *
     * @param request request registrazione
     * @return response con token JWT
     */
    public AuthResponse register(AuthRegisterRequest request) {

        // 1) evita email duplicate
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email già registrata: " + request.getEmail());
        }

        // 2) costruzione utente
        User u = new User();
        u.setName(request.getName());
        u.setSurname(request.getSurname());
        u.setEmail(request.getEmail());

        // 3) password hashata con BCrypt
        u.setPassword(passwordEncoder.encode(request.getPassword()));

        // 4) ruolo assegnato dal backend (registrazione pubblica)
        u.setRole(Role.USER);

        // createdAt NOT NULL
        if (u.getCreatedAt() == null) {
            u.setCreatedAt(LocalDateTime.now());
        }

        User saved = userRepository.save(u);

        // 5) genera JWT
        String token = jwtService.generateToken(saved.getEmail(), saved.getRole().name());

        return new AuthResponse(token, saved.getEmail(), saved.getRole().name());
    }

    /**
     * Login: valida email/password e restituisce JWT.
     *
     * @param request request login
     * @return response con token JWT
     */
    public AuthResponse login(AuthLoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            // 401, non 400
            throw new UnauthorizedException("Credenziali non valide");
        }

        // Se l'utente non esiste, per sicurezza restituiamo comunque 401 (non riveliamo l'esistenza dell'email)
        User u = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Credenziali non valide"));

        String token = jwtService.generateToken(u.getEmail(), u.getRole().name());

        return new AuthResponse(token, u.getEmail(), u.getRole().name());
    }

    /**
     * Recupera l'utente autenticato dal SecurityContext (JWT).
     *
     * @return User autenticato
     */
    public User getAuthenticatedUser() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Utente non autenticato");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Utente autenticato non trovato"));
    }
}




