package com.annie.p3.rental_api.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class RentalEntity {

	/** Identifiant généré par la base de données. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Integer id;

	/** Nom de l’annonce. */
	@Column(nullable = false)
	private String name;

	/** Surface du logement. */
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal surface;

	/** Prix de la location. */
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	/** URL de l’image de l’annonce. */
	private String picture;

	/** Description du logement. */
	@Column(nullable = false, length = 2000)
	private String description;

	/** Identifiant du propriétaire de l’annonce. */
	@Column(name = "owner_id", nullable = false)
	private Integer ownerId;

	/** Propriétaire associé à l’identifiant enregistré dans {@code ownerId}. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false, insertable = false, updatable = false)
	private UserEntity owner;

	/** Date de création de l’annonce. */
	@Column(name = "created_at")
	private Instant createdAt;

	/** Date de dernière modification de l’annonce. */
	@Column(name = "updated_at")
	private Instant updatedAt;

	/**
	 * Construit une nouvelle annonce à enregistrer.
	 *
	 * @param name nom de l’annonce
	 * @param surface surface du logement
	 * @param price prix de la location
	 * @param picture URL de l’image
	 * @param description description du logement
	 * @param ownerId identifiant du propriétaire
	 */
	public RentalEntity(String name, BigDecimal surface, BigDecimal price, String picture,
			String description, Integer ownerId) {
		this.name = name;
		this.surface = surface;
		this.price = price;
		this.picture = picture;
		this.description = description;
		this.ownerId = ownerId;
	}

	/**
	 * Modifie les informations de l’annonce et actualise sa date de modification.
	 *
	 * @param name        nouveau nom de l’annonce
	 * @param surface     nouvelle surface du logement
	 * @param price       nouveau prix de la location
	 * @param description nouvelle description du logement
	 */
	public void updateDetails(String name, BigDecimal surface, BigDecimal price, String description) {
		this.name = name;
		this.surface = surface;
		this.price = price;
		this.description = description;
		this.updatedAt = Instant.now();
	}

	/**
	 * Initialise les dates de création et de modification d'une nouvelle annonce.
	 */
	public void updateTimestamps() {
		this.createdAt = Instant.now();
		this.updatedAt = Instant.now();
	}
}
