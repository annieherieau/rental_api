package com.annie.p3.rental_api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Champs modifiables lors d’une mise à jour d’annonce.
 *
 * @param name
 * @param surface
 * @param price
 * @param description
 */
public record RentalUpdateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull @Digits(integer = 8, fraction = 2) BigDecimal surface,
        @NotNull @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotBlank @Size(max = 2000) String description) {
}
