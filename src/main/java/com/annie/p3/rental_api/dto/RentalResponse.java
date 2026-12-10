package com.annie.p3.rental_api.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Value;

/**
 * Représente une annonce dans les réponses de liste et de détail de l’API.
 */
@Value // génère le constructeur et les getters
// Javadoc analyse les sources sans le constructeur généré par Lombok.
@SuppressWarnings("doclint:missing")
public class RentalResponse {

    /** Identifiant de l’annonce. */
    Integer id;

    /** Nom de l’annonce. */
    String name;

    /** Surface du logement. */
    BigDecimal surface;

    /** Prix de la location. */
    BigDecimal price;

    /** URL de l’image. */
    String picture;

    /** Description du logement. */
    String description;

    /** Identifiant du propriétaire. */
    @JsonProperty("owner_id")
    Integer ownerId;

    /** Date de création. */
    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
    Instant createdAt;

    /** Date de dernière modification. */
    @JsonProperty("updated_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
    Instant updatedAt;
}
