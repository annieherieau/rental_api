package com.annie.p3.rental_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Données reçues pour créer un message sur une annonce.
 *
 * @param message corps du message
 * @param rentalId identifiant de l’annonce transmis dans le champ JSON {@code rental_id}
 */
public record MessageCreateRequest(@NotBlank @Size(max = 2000) String message,
		@JsonProperty("rental_id") @NotNull @Positive Integer rentalId) {

}
