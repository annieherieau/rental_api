package com.annie.p3.rental_api.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Représente une annonce de location enregistrée dans la table {@code RENTALS}.
 */
@Entity
@Table(name = "RENTALS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal surface;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private String picture;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public void updateDetails(String name, BigDecimal surface, BigDecimal price, String description) {
        this.name = name;
        this.surface = surface;
        this.price = price;
        this.description = description;
        this.updatedAt = Instant.now();
    }
    
    public void updateTimestamps() {
    	this.createdAt = Instant.now();
    	this.updatedAt = Instant.now();
	}
}
