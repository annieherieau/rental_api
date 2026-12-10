package com.annie.p3.rental_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.annie.p3.rental_api.entity.RentalEntity;

/**
 * Dépôt Spring Data JPA des annonces de location.
 */
public interface RentalRepository extends JpaRepository<RentalEntity, Integer> {
}
