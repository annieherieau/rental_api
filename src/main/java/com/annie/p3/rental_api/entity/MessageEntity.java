/**
 * 
 */
package com.annie.p3.rental_api.entity;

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
 * Représente un message envoyé sur une annonce par un utilisateur 
 * dans la table {@code MESSAGES}.
 */
@Entity
@Table(name = "MESSAGES")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class MessageEntity {
	
	/** Identifiant généré par la base de données. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Integer id;
	
	/** Corps du message. */
	@Column(nullable = false, length = 2000)
	private String message;

	/** Auteur du message. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;
	
	/** Annonce à laquelle le message est rattaché. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "rental_id", nullable = false)
	private RentalEntity rental;
	
	/** Date du message. */
	@Column(name = "created_at")
	private Instant createdAt;

	/** Date de dernière modification du message. */
	@Column(name = "updated_at")
	private Instant updatedAt;

	/**
	 * Construit un message associé à son auteur et à son annonce.
	 *
	 * @param message corps du message
	 * @param user auteur du message
	 * @param rental annonce concernée
	 */
	public MessageEntity(String message, UserEntity user, RentalEntity rental) {
		this.message = message;
		this.user = user;
		this.rental = rental;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

}
