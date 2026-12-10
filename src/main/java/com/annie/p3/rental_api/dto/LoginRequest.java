package com.annie.p3.rental_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Identifiants envoyés pour se connecter.
 *
 * @param email email de l'utilisateur
 * @param password mot de passe de l'utilisateur
 */
public record LoginRequest (
	  @NotBlank @Size(max = 255) String email,
	  @NotBlank @Size(max = 255) String password) {

}
