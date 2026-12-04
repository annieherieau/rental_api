package com.annie.p3.rental_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.annie.p3.rental_api.entity.UserEntity;

/**
 * Dépôt Spring Data JPA des utilisateurs.
 */
public interface UserRepository extends JpaRepository<UserEntity, Integer> {
	Optional<UserEntity> findByEmail(String email);
}
