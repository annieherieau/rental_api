package com.annie.p3.rental_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.exception.OwnerNotFoundException;
import com.annie.p3.rental_api.exception.RentalAccessDeniedException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.service.RentalService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Expose les routes REST de gestion des annonces de location et délègue les
 * opérations de gestion au service {@link RentalService}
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
	 * @return statut 200 avec l’annonce
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@GetMapping("/{id}")
	public ResponseEntity<RentalResponse> getOne(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(rentalService.findById(id));
	}

	/**
	 * Crée une annonce pour {@code POST /api/rentals}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @param userId identifiant du propriétaire authentifié
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws OwnerNotFoundException si le propriétaire est introuvable
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request,
			@AuthenticationPrincipal Integer userId) {

		Integer id = rentalService.create(request, userId);

		// Uri de l'annonce crée
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();

		// Statut 201
		return ResponseEntity.created(location).body(new ApiMessageResponse("Rental created !"));
	}

	/**
	 * Met à jour une annonce pour {@code PUT /api/rentals/{id}}.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request champs à mettre à jour
	 * @param userId identifiant de l’utilisateur authentifié
	 * @return réponse HTTP 200 avec le message de confirmation
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiMessageResponse> update(@PathVariable("id") Integer id,
			@Valid @RequestBody RentalUpdateRequest request, @AuthenticationPrincipal Integer userId) {

		rentalService.update(id, request, userId);

		// statut 200
		return ResponseEntity.ok(new ApiMessageResponse("Rental updated !"));
	}

	/**
	 * Renvoie une réponse HTTP 400 pour un propriétaire inexistant.
	 *
	 * @param exception exception signalant le propriétaire introuvable
	 * @return réponse HTTP 400 avec le message d’erreur
	 */
	@ExceptionHandler(OwnerNotFoundException.class)
	public ResponseEntity<ApiMessageResponse> handleOwnerNotFound(OwnerNotFoundException exception) {
		return ResponseEntity.badRequest().body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 403 si l'utilisateur connecté n'est pas le propriétaire
	 *
	 * @param exception erreur signalant une modification refusée
	 * @return réponse HTTP 403 avec le message d’erreur
	 */
	@ExceptionHandler(RentalAccessDeniedException.class)
	public ResponseEntity<ApiMessageResponse> handleRentalAccessDenied(RentalAccessDeniedException exception) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiMessageResponse(exception.getMessage()));
	}
}
