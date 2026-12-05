package com.annie.p3.rental_api.entity;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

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

	/** Email de l'utilisateur */
	@Column(nullable = false, length = 255)
	private String email;

	/** Nom de l'utilisateur */
	@Column(nullable = false, length = 255)
	private String name;

	/** Mot de passe de l'utilisateur. */
	@Column(nullable = false, length = 255)
	private String password;

	/** Date de création de l'utilisateur. */
	@Column(name = "created_at")
	private Instant createdAt;

	/** Date de dernière modification de l'utilisateur. */
	@Column(name = "updated_at")
	private Instant updatedAt;

	/**
	 * Construit un nouvel utilisateur à enregistrer
	 * 
	 * @param name  nom de l'utilisateur
	 * @param email email de l'utilisateur
	 */
	public UserEntity(String name, String email) {
		this.name = name;
		this.email = email;
		this.createdAt = Instant.now();
		this.updatedAt = Instant.now();
	}

	/**
	 * défini le mot de passe
	 * 
	 * @param hashedPassword mot de passe haché
	 */
	public void setPassword(@Nullable String hashedPassword) {
		this.password = hashedPassword;
	}

}
