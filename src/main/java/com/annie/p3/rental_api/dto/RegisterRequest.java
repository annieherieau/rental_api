/**
 * 
 */
package com.annie.p3.rental_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Données envoyées pour créer un compte utilisateur.
 *
 * @param name nom de l’utilisateur
 * @param email adresse de l’utilisateur
 * @param password mot de passe de l’utilisateur
 */
public record RegisterRequest (
		  @NotBlank @Size(max = 255) String name,
		  @NotBlank @Size(max = 255) String email,
		  @NotBlank @Size(max = 255) String password) {

	}
