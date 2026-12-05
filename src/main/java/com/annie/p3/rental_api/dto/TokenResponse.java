package com.annie.p3.rental_api.dto;

/**
 * Réponse envoyée après une inscription ou une connexion réussie.
 *
 * @param token jeton JWT à envoyer dans l’en-tête {@code Authorization: Bearer <token>}
 */
public record TokenResponse(String token) {
}
