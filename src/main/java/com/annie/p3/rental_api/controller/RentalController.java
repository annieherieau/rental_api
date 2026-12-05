package com.annie.p3.rental_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws UserNotFoundException si le propriétaire est introuvable
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request,
			@AuthenticationPrincipal Integer userId) {

		// TODO statut 401 authentification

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
	 * @return réponse HTTP 200 avec le message de confirmation
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiMessageResponse> update(@PathVariable("id") Integer id,
			@Valid @RequestBody RentalUpdateRequest request, @AuthenticationPrincipal Integer userId) {

		rentalService.update(id, request, userId);

		// TODO statut 403 user n'est pas le propriétaire : faire un message
		// statut 200
		return ResponseEntity.ok(new ApiMessageResponse("Rental updated !"));
	}

	/**
	 * Renvoie une réponse HTTP 400 pour un propriétaire inexistant.
	 *
	 * @param exception exception signalant le propriétaire introuvable
	 * @return réponse HTTP 400 avec le message d’erreur
	 */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiMessageResponse> handleOwnerNotFound(UserNotFoundException exception) {
		return ResponseEntity.badRequest().body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 404 si une annonce n'existe pas
	 *
	 * @param exception exception contenant l’identifiant de l’annonce introuvable
	 * @return réponse HTTP 404 avec le message d’erreur
	 */
	@ExceptionHandler(RentalNotFoundException.class)
	public ResponseEntity<ApiMessageResponse> handleRentalNotFound(RentalNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 500 avec un message générique en cas d’erreur
	 * d’accès à la base.
	 *
	 * @param exception erreur d’accès à la base
	 * @return réponse HTTP 500 avec un message générique
	 */
	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ApiMessageResponse> handleDataAccessException(DataAccessException exception) {
		return ResponseEntity.internalServerError().body(new ApiMessageResponse("Database operation failed"));
	}
	
	/**
	 * Renvoie une réponse HTTP 403 si l'utilisateur connecté n'est pas le propriétaire
	 *
	 * @param exception 
	 * @return réponse HTTP 403 avec le message d’erreur
	 */
	@ExceptionHandler(RentalAccessDeniedException.class)
	public ResponseEntity<ApiMessageResponse> handleRentalAccessDenied(RentalAccessDeniedException exception) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 400 lorsque le corps de la requête est illisible ou
	 * que ses données ne respectent pas les règles de validation.
	 *
	 * @param exception erreur de lecture ou de validation du corps de la requête
	 * @return réponse HTTP 400 avec un message générique ou le message d'erreur
	 *         associé à un champ
	 */
	@ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class })
	public ResponseEntity<ApiMessageResponse> handleValidationError(Exception exception) {

		String message = "Invalid request body";

		if (exception instanceof MethodArgumentNotValidException validationException) {
			FieldError error = validationException.getBindingResult().getFieldError();

			if (error == null) {
				message = "Invalid request";
			} else {
				message = error.getField() + ": " + error.getDefaultMessage();
			}
		}

		return ResponseEntity.badRequest().body(new ApiMessageResponse(message));
	}
}
