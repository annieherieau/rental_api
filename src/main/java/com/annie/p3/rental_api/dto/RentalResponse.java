package com.annie.p3.rental_api.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.annie.p3.rental_api.entity.Rental;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Mapping d’une annonce
 *
 * @param id
 * @param name
 * @param surface
 * @param price
 * @param picture URL de l’image
 * @param description
 * @param ownerId identifiant du propriétaire
 * @param createdAt
 * @param updatedAt
 */
public record RentalResponse(
        Integer id,
        String name,
        BigDecimal surface,
        BigDecimal price,
        String picture,
        String description,
        @JsonProperty("owner_id") Integer ownerId,
        @JsonProperty("created_at")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
        Instant createdAt,
        @JsonProperty("updated_at")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
        Instant updatedAt) {

    public static RentalResponse from(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getName(),
                rental.getSurface(),
                rental.getPrice(),
                rental.getPicture(),
                rental.getDescription(),
                rental.getOwnerId(),
                rental.getCreatedAt(),
                rental.getUpdatedAt());
    }
}
