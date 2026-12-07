package com.annie.p3.rental_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.exception.OwnerNotFoundException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.service.RentalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * Expose les routes REST de gestion des annonces de location et délègue les
 * opérations de gestion au service {@link RentalService}
 */
@Tag(name = "Annonces")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/rentals")
@Slf4j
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
	@Operation(summary = "Lister les annonces",
			description = "Renvoie les annonces dans le tableau rentals.")
	@ApiResponse(responseCode = "200", description = "Liste des annonces", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping
	public Map<String, List<RentalResponse>> listRentals() {
		List<RentalResponse> rentals = rentalService.findAll();
		log.debug("Rentals listed (count={})", rentals.size());
		return Map.of("rentals", rentals);
	}

	/**
	 * Renvoie le détail d’une annonce pour {@code GET /api/rentals/{id}}.
	 *
	 * @param id identifiant de l’annonce
	 * @return statut 200 avec l’annonce
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@Operation(summary = "Consulter une annonce",
			description = "Recherche une annonce par son identifiant.")
	@ApiResponse(responseCode = "200", description = "Détail de l’annonce", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "404", description = "Annonce introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping("/{id}")
	public ResponseEntity<RentalResponse> getOne(@PathVariable("id") Integer id) {
		RentalResponse rental = rentalService.findById(id);
		log.debug("Rental retrieved (id={})", id);
		return ResponseEntity.ok(rental);
	}

	/**
	 * Crée une annonce pour {@code POST /api/rentals}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @param userId identifiant du propriétaire authentifié
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws OwnerNotFoundException si le propriétaire est introuvable
	 */
	@Operation(summary = "Créer une annonce",
			description = "Crée une annonce pour le compte authentifié. Le champ picture peut contenir une URL d’image.")
	@ApiResponse(responseCode = "201", description = "Annonce créée", useReturnTypeSchema = true,
			headers = @Header(name = "Location", description = "URI de l’annonce créée", schema = @Schema(type = "string")))
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide ou propriétaire introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request,
			@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {

		Integer id = rentalService.create(request, userId);
		log.info("Rental created (id={})", id);

		// Uri de l'annonce crée
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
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
	@Operation(summary = "Modifier une annonce",
			description = "Met à jour les informations de l’annonce. Cette opération est réservée à son propriétaire.")
	@ApiResponse(responseCode = "200", description = "Annonce mise à jour", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "403", description = "L’utilisateur n’est pas propriétaire de l’annonce",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "404", description = "Annonce introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@PutMapping("/{id}")
	public ResponseEntity<ApiMessageResponse> update(@PathVariable("id") Integer id,
			@Valid @RequestBody RentalUpdateRequest request, @Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {

		rentalService.update(id, request, userId);
		log.info("Rental updated (id={})", id);
		return ResponseEntity.ok(new ApiMessageResponse("Rental updated !"));
	}
}
