package com.annie.p3.rental_api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.repository.RentalRepository;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalRepository rentalRepository;

    public RentalController(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    @GetMapping
    public Map<String, List<RentalResponse>> listRentals() {
        List<RentalResponse> rentals = rentalRepository.findAll().stream()
                .map(RentalResponse::from)
                .toList();
        return Map.of("rentals", rentals);
    }
}
