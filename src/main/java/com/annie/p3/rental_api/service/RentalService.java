package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.repository.RentalRepository;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    // Liste des annonces
    public List<RentalResponse> findAll() {
        return rentalRepository.findAll().stream()
                .map(RentalResponse::from)
                .toList();
    }

    // Détail d'une annonce
    public Optional<RentalResponse> findById(Integer id) {
        return rentalRepository.findById(id).map(RentalResponse::from);
    }
}
