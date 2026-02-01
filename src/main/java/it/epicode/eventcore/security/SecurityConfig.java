package it.epicode.eventcore.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configurazione Spring Security basata su JWT.
 *
 * <p>
 * Regole principali (allineate alle best practices d'esame):
 * - /auth/** e /error: pubblici
 * - /geocoding/** (GET): pubblico (API esterna)
 * - /categories/**, /locations/**, /ticket-types/**: solo ADMIN
 * - /users/**: solo ADMIN
 * - /users/me/**: autenticato
 * - /events/**:
 *   - GET: pubblico
 *   - POST/PUT/DELETE: ADMIN o ORGANIZER
 * - /bookings:
 *   - GET /bookings: solo ADMIN
 *   - resto: autenticato
 * - /reviews/**:
 *   - GET: pubblico
 *   - POST/PUT/DELETE: autenticato (con check nel service)
 * </p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    /**
     * Costruttore con DI.
     *
     * @param jwtAuthenticationFilter filtro JWT
     * @param authenticationEntryPoint entry point per 401 custom
     */
    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    /**
     * Password encoder BCrypt.
     *
     * @return encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager ottenuto dalla configurazione Spring.
     *
     * @param config AuthenticationConfiguration
     * @return AuthenticationManager
     * @throws Exception in caso di errore
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Security filter chain (JWT stateless).
     *
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception in caso di errore
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // CSRF disabilitato (API stateless)
        http.csrf(csrf -> csrf.disable());

        // Sessione stateless
        http.sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // Entry point custom per 401
        http.exceptionHandling(ex ->
                ex.authenticationEntryPoint(authenticationEntryPoint)
        );

        http.authorizeHttpRequests(auth -> auth

                // Pubblico
                .requestMatchers("/auth/**", "/error").permitAll()

                // Geocoding API esterna (GET pubblico)
                .requestMatchers(HttpMethod.GET, "/geocoding/**").permitAll()

                // Reviews: GET pubblico
                .requestMatchers(HttpMethod.GET, "/reviews/**").permitAll()

                // Debug (mai pubblico)
                .requestMatchers("/debug/**").hasRole("ADMIN")

                // Risorse ADMIN
                .requestMatchers("/categories/**", "/locations/**", "/ticket-types/**").hasRole("ADMIN")

                // Users
                .requestMatchers("/users/me", "/users/me/**").authenticated()
                .requestMatchers("/users/**").hasRole("ADMIN")

                // Bookings
                .requestMatchers(HttpMethod.GET, "/bookings", "/bookings/").hasRole("ADMIN")
                .requestMatchers("/bookings/**").authenticated()

                // Events
                .requestMatchers(HttpMethod.GET, "/events/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/events/**").hasAnyRole("ADMIN", "ORGANIZER")
                .requestMatchers(HttpMethod.PUT, "/events/**").hasAnyRole("ADMIN", "ORGANIZER")
                .requestMatchers(HttpMethod.DELETE, "/events/**").hasAnyRole("ADMIN", "ORGANIZER")

                // Tutto il resto autenticato
                .anyRequest().authenticated()
        );

        // Filtro JWT
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}











