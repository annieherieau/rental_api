package com.annie.p3.rental_api.config;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.annie.p3.rental_api.service.JwtService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/** Identifie le compte à partir du jeton Bearer envoyé par le client. */
@Slf4j
class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    /**
     * Initialise le filtre avec le service de vérification des jetons.
     *
     * @param jwtService service qui valide le jeton et lit l’identifiant du compte
     */
    JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /** Lit l’en-tête Authorization et poursuit la chaîne de filtres. */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.regionMatches(true, 0,
                BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            String token = authorization.substring(BEARER_PREFIX.length()).trim();
            authenticate(token);
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Place l’identifiant du compte authentifié dans le contexte Spring Security.
     */
    private void authenticate(String token) {
        try {
            Integer userId = jwtService.extractUserId(token);
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(userId, null, List.of()));
            SecurityContextHolder.setContext(context);
        } catch (JwtException | IllegalArgumentException exception) {
            // La requête reste anonyme et sera refusée si la route est protégée.
            SecurityContextHolder.clearContext();
            log.debug("Authentification JWT ignorée (cause={})", exception.getClass().getSimpleName());
        }
    }
}
