package com.annie.p3.rental_api.entity;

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
 * Représente un utilisateur dans la table {@code USERS}.
 */
@Entity
@Table(name = "USERS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class UserEntity {
	/** Identifiant généré par la base de données. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Integer id;
	
	/** Corps du message. */
	@Column(nullable = false, length = 255)
	private String email;

	/** Corps du message. */
	@Column(nullable = false, length = 255)
	private String name;
	
	/** Corps du message. */
	@Column(nullable = false, length = 255)
	private String password;
	
	/** Date du message. */
	@Column(name = "created_at")
	private Instant createdAt;

	/** Date de dernière modification du message. */
	@Column(name = "updated_at")
	private Instant updatedAt;

}
