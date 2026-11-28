package com.annie.p3.rental_api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.service.RentalService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Expose les routes REST de gestion des annonces de location et délègue les
 * opérations de gestion au service {@link RentalService}
 * 
 * TODO : accès si authentification
 */
@RestController
@RequestMapping("/api/rentals")
public class RentalController {

	/**
	 * Service auquel le contrôleur délègue les opérations sur les annonces.
	 */
	private final RentalService rentalService;

	/**
	 * Initialise le contrôleur avec le service de gestion des annonces.
	 * 
	 * @param rentalService service de gestion des annonces
	 */
	public RentalController(RentalService rentalService) {
		this.rentalService = rentalService;
	}

	/**
	 * Renvoie la liste des annonces pour {@code GET /api/rentals}.
	 * 
	 * @return liste des annonces sous la clé {@code rentals}
	 */
	@GetMapping
	public Map<String, List<RentalResponse>> listRentals() {
		return Map.of("rentals", rentalService.findAll());
	}

	/**
	 * Renvoie le détail d’une annonce pour {@code GET /api/rentals/{id}}.
	 *
	 * @param id identifiant de l’annonce
	 * @return statut 200 avec l’annonce ou 404 si elle est introuvable
	 */
	@GetMapping("/{id}")
	public ResponseEntity<RentalResponse> getOne(@PathVariable("id") Integer id) {
		// TODO statut 401 authentification
		// statut 200 ou 404
		return ResponseEntity.of(rentalService.findById(id));
	}

	/**
	 * Crée une annonce pour {@code POST /api/rentals}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @return statut 200 avec un message de confirmation ou 500 si la sauvegarde
	 *         échoue
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request) {

		if (!rentalService.create(request)) {
			// statut 500
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiMessageResponse("Rental creation failed"));
		}

		// TODO statut 401 authentification
		// TODO statut 400 champs invalides: faire un message
		// Statut 200 ou 400
		return ResponseEntity.ok(new ApiMessageResponse("Rental created !"));
	}

	/**
	 * Met à jour une annonce pour {@code PUT /api/rentals/{id}} si l'utilisateur
	 * connecté est le propriétaire de l'annonce.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request champs à mettre à jour
	 * @return statut 200 avec un message de confirmation ou 404 si l’annonce est
	 *         introuvable
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiMessageResponse> update(@PathVariable("id") Integer id,
			@Valid @RequestBody RentalUpdateRequest request) {
		// statut 404
		if (!rentalService.update(id, request)) {
			return ResponseEntity.notFound().build();
		}

		// TODO statut 401 authentification
		// TODO statut 400 champs invalides: faire un message
		// TODO statut 403 user n'est pas le propriétaire : faire un message
		// statut 200 ou 400
		return ResponseEntity.ok(new ApiMessageResponse("Rental updated !"));
	}

}
