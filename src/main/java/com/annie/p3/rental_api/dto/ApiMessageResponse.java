package com.annie.p3.rental_api.dto;

/**
 * Réponse de l’API contenant un message.
 *
 * @param message texte renvoyé au client
 */
public record ApiMessageResponse(String message) {
}
