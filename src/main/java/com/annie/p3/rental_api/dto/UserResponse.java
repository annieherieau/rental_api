package com.annie.p3.rental_api.dto;


import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Value;

/**
 * Représente le profil utilisateur renvoyé par l’API.
 */
@Value
public class UserResponse {
	/** Identifiant de l'utilisateur. */
    Integer id;

    /** Nom de l'utilisateur. */
    String name;
    
    /** Email de l'utilisateur. */
    String email;
    

    /** Date de création. */
    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
    Instant createdAt;

    /** Date de dernière modification. */
    @JsonProperty("updated_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd", timezone = "UTC")
    Instant updatedAt;
}
