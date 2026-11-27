package com.annie.p3.rental_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.annie.p3.rental_api.entity.Rental;

public interface RentalRepository extends JpaRepository<Rental, Integer> {
}
