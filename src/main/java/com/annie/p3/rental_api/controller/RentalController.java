package com.annie.p3.rental_api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.MessageResponse;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.entity.Rental;
import com.annie.p3.rental_api.service.RentalService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * Reçoit la requête, délègue au service et construit la réponse HTTP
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
    	// statuts 200 ou 404
    	return ResponseEntity.of(rentalService.findById(id));
    }
    
    // création d'une annonce
    @PostMapping
    public ResponseEntity<MessageResponse> create(@Valid @RequestBody Rental rental) {
        
    	if (!rentalService.create(rental)) {
        	// statut 500
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Rental creation failed"));
        }

        return ResponseEntity.ok(new MessageResponse("Rental created !"));
    }
    
    // mise à jour d'une annonce
    @PutMapping("/{id}")
    public ResponseEntity<MessageResponse> update(
            @PathVariable("id") Integer id, @Valid @RequestBody RentalUpdateRequest request) {
        
    	if (!rentalService.update(id, request)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(new MessageResponse("Rental updated !"));
    }
    
    
}
