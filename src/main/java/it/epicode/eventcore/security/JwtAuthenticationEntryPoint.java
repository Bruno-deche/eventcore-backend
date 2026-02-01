package it.epicode.eventcore.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.OffsetDateTime;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        String body = """
            {
              "timestamp": "%s",
              "status": 401,
              "error": "Unauthorized",
              "message": "Token mancante o non valido",
              "path": "%s"
            }
            """.formatted(
                OffsetDateTime.now(),
                request.getRequestURI()
        );

        response.getWriter().write(body);
    }
}
