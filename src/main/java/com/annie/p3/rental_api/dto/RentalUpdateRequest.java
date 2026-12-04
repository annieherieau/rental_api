package com.annie.p3.rental_api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Champs modifiables lors d’une mise à jour d’annonce.
 *
 * @param name nouveau nom de l’annonce
 * @param surface nouvelle surface du logement
 * @param price nouveau prix de la location©
 * @param description nouvelle description du logement
 */
public record RentalUpdateRequest(@NotBlank @Size(max = 255) String name,
		@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal surface,
		@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
		@NotBlank @Size(max = 2000) String description) {
}
