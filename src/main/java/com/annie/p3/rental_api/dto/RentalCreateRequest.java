package com.annie.p3.rental_api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Données reçues pour créer une annonce.
 *
 * @param name nom de l’annonce
 * @param surface surface du logement
 * @param price prix de la location
 * @param picture URL facultative de l’image
 * @param description description du logement
 */
public record RentalCreateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal surface,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @Size(max = 255) String picture,
        @NotBlank @Size(max = 2000) String description) {

    /**
     * Champs texte du formulaire multipart, soumis aux mêmes règles de validation qu’en JSON.
     * La partie fichier est reçue séparément par le contrôleur.
     */
    public record Form(
            @NotBlank @Size(max = 255) String name,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal surface,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
            @NotBlank @Size(max = 2000) String description) {
    }
}
