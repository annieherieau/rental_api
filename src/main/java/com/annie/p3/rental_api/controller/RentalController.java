package com.annie.p3.rental_api.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.entity.Rental;
import com.annie.p3.rental_api.repository.RentalRepository;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalRepository rentalRepository;

    public RentalController(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    // Liste des annonces
    @GetMapping
    public Map<String, List<RentalResponse>> listRentals() {
        List<RentalResponse> rentals = rentalRepository.findAll().stream()
                .map(RentalResponse::from)
                .toList();
        return Map.of("rentals", rentals);
    }
    
    // Détail d'une annonce
 	@GetMapping("/{id}")
 	public ResponseEntity<?> getOne(@PathVariable("id") Integer id) {

 		Optional<Rental> rental = rentalRepository.findById(id);
 		// renvoie 200 ou 404
 		return ResponseEntity.of(rental.map(RentalResponse::from));

 	}
}
