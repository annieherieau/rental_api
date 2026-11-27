package com.annie.p3.rental_api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.service.RentalService;

/**
 * 
 */
@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    // Liste des annonces
    @GetMapping
    public Map<String, List<RentalResponse>> listRentals() {
        return Map.of("rentals", rentalService.findAll());
    }

    // Détail d'une annonce
    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> getOne(@PathVariable("id") Integer id) {
        return ResponseEntity.of(rentalService.findById(id));
    }
}
