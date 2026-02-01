package it.epicode.eventcore.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Service responsabile della generazione e validazione dei JWT.
 */
@Service
public class JwtService {

    private final Key key;
    private final long expirationMillis;

    /**
     * Costruttore che prepara la chiave e la scadenza.
     *
     * @param secret chiave segreta letta da application.yml
     * @param expirationMinutes minuti di durata del token
     */
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes}") long expirationMinutes) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("jwt.secret mancante o vuota. Inseriscila in application.yml");
        }

        // HS256 richiede almeno 256 bit => 32 byte minimi
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException(
                    "jwt.secret troppo corta: servono almeno 32 caratteri (256 bit) per HS256."
            );
        }

        if (expirationMinutes <= 0) {
            throw new IllegalStateException("jwt.expiration-minutes deve essere > 0");
        }

        this.key = Keys.hmacShaKeyFor(secretBytes);
        this.expirationMillis = expirationMinutes * 60_000L;
    }

    /**
     * Genera un token JWT usando l'email come subject e il ruolo come claim.
     *
     * @param email email utente (subject)
     * @param role  ruolo utente
     * @return token JWT
     */
    public String generateToken(String email, String role) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Impossibile generare JWT: email mancante/vuota");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Impossibile generare JWT: role mancante/vuoto");
        }

        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(exp)
                .claim("role", role)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Estrae il subject (email) dal token.
     *
     * @param token token JWT
     * @return subject/email
     */
    public String extractSubject(String token) {
        return parse(token).getBody().getSubject();
    }

    /**
     * Estrae il ruolo dal token (claim "role").
     *
     * @param token token JWT
     * @return role come String (es. "ADMIN", "ORGANIZER", "USER")
     */
    public String extractRole(String token) {
        Object role = parse(token).getBody().get("role");
        return role != null ? role.toString() : null;
    }

    /**
     * Verifica se il token è valido (firma + scadenza).
     *
     * @param token token JWT
     * @return true se valido e non scaduto
     */
    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (ExpiredJwtException ex) {
            // Token valido come firma ma scaduto
            return false;
        } catch (JwtException | IllegalArgumentException ex) {
            // Token malformato, firma errata, ecc.
            return false;
        }
    }

    /**
     * Parsing interno con validazione firma.
     *
     * @param token token
     * @return Jws claims
     */
    private Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }
}


