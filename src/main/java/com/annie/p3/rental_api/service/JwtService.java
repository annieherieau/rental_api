package com.annie.p3.rental_api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import lombok.extern.slf4j.Slf4j;

/** Signe les jetons JWT et vérifie leur validité. */
@Service
@Slf4j
public class JwtService {

    private final SecretKey signingKey;
    private final Duration expiration;
    private final JwtParser parser;

    /**
     * Prépare la clé de signature et configure la vérification en HS256.
     *
     * @param secret     clé de signature encodée en Base64
     * @param expiration durée de validité des jetons
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") Duration expiration) {
        if (expiration.compareTo(Duration.ofSeconds(1)) < 0) {
            throw new IllegalArgumentException("app.jwt.expiration must be at least one second");
        }

        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiration = expiration;
        this.parser = Jwts.parser()
                .verifyWith(signingKey)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build();
    }

    /**
     * Crée un jeton signé qui expire à la fin de la durée configurée.
     *
     * @param userId identifiant du compte, enregistré dans le champ {@code sub}
     * @return jeton JWT signé
     */
    public String generateToken(Integer userId) {
        log.info("Entrée dans JwtService.generateToken");
        log.debug("Génération des claims du JWT (userId={})", userId);
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expiration)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Vérifie la signature et l’expiration du jeton, puis lit l’identifiant
     * du compte dans le champ {@code sub}.
     *
     * @param token jeton JWT reçu du client
     * @return identifiant du compte
     * @throws io.jsonwebtoken.JwtException si le jeton est invalide ou expiré
     */
    public Integer extractUserId(String token) {
        log.info("Entrée dans JwtService.extractUserId");
        log.debug("Lecture des claims du JWT");
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (claims.getExpiration() == null) {
            throw new MalformedJwtException("Missing token expiration");
        }

        try {
            return Integer.valueOf(claims.getSubject());
        } catch (NumberFormatException exception) {
            throw new MalformedJwtException("Invalid token subject", exception);
        }
    }
}
