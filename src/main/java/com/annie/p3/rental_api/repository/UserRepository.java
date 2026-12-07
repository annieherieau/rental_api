package com.annie.p3.rental_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.annie.p3.rental_api.entity.UserEntity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dépôt Spring Data JPA des utilisateurs.
 */
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

	/**
	 * Projection contenant l'identifiant de l'utilisateur et son mot de passe
	 * haché,
	 * utilisés lors de la connexion.
	 */
	interface LoginCredentials {
		Integer getId();

		String getPassword();
	}

	/**
	 * Recherche un utilisateur par son adresse email.
	 *
	 * @param email adresse email recherchée
	 * @return utilisateur trouvé ou résultat vide
	 */
	@Query("select u.id as id, u.password as password from UserEntity u where u.email = :email")
	Optional<LoginCredentials> findPasswordByEmail(@Param("email") String email);

	/**
	 * Vérifie l'existance de l'email
	 * 
	 * @param email adresse email recherchée
	 * @return boolean {@code true} si trouvé
	 */
	boolean existsByEmail(@NotBlank @Size(max = 255) String email);

}
