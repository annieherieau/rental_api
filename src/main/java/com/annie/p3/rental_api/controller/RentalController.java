package com.annie.p3.rental_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.exception.OwnerNotFoundException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.service.RentalPictureStorage;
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

	/** Stockage des images envoyées avec les annonces. */
	private final RentalPictureStorage pictureStorage;

	/**
	 * Initialise le contrôleur avec le service de gestion des annonces.
	 * 
	 * @param rentalService  service de gestion des annonces
	 * @param pictureStorage stockage local des images
	 */
	public RentalController(RentalService rentalService, RentalPictureStorage pictureStorage) {
		this.rentalService = rentalService;
		this.pictureStorage = pictureStorage;
	}

	/**
	 * Renvoie la liste des annonces pour {@code GET /api/rentals}.
	 * 
	 * @return liste des annonces sous la clé {@code rentals}
	 */
	@Operation(summary = "Lister les annonces", description = "Renvoie les annonces dans le tableau rentals.")
	@ApiResponse(responseCode = "200", description = "Liste des annonces", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré", content = @Content)
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping
	public Map<String, List<RentalResponse>> listRentals() {
		log.info("Entrée dans RentalController.listRentals");
		List<RentalResponse> rentals = rentalService.findAll();
		log.debug("Annonces listées (nombre={})", rentals.size());
		return Map.of("rentals", rentals);
	}

	/**
	 * Renvoie le détail d’une annonce pour {@code GET /api/rentals/{id}}.
	 *
	 * @param id identifiant de l’annonce
	 * @return statut 200 avec l’annonce
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@Operation(summary = "Consulter une annonce", description = "Recherche une annonce par son identifiant.")
	@ApiResponse(responseCode = "200", description = "Détail de l’annonce", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré", content = @Content)
	@ApiResponse(responseCode = "404", description = "Annonce introuvable", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping("/{id}")
	public ResponseEntity<RentalResponse> getOne(@PathVariable("id") Integer id) {
		log.info("Entrée dans RentalController.getOne");
		RentalResponse rental = rentalService.findById(id);
		log.debug("Annonce récupérée (id={})", id);
		return ResponseEntity.ok(rental);
	}

	/**
	 * Crée une annonce à partir d’un corps JSON pour {@code POST /api/rentals}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @param userId  identifiant du propriétaire authentifié
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws OwnerNotFoundException si le propriétaire est introuvable
	 */
	@Operation(summary = "Créer une annonce", description = "Crée une annonce pour le compte authentifié. Le champ picture peut contenir une URL d’image.")
	@ApiResponse(responseCode = "201", description = "Annonce créée", useReturnTypeSchema = true, headers = @Header(name = "Location", description = "URI de l’annonce créée", schema = @Schema(type = "string")))
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide ou propriétaire introuvable", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré", content = @Content)
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request,
			@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {
		log.info("Entrée dans RentalController.create");
		log.debug("Traitement de la création d’annonce en JSON (ownerId={})", userId);

		Integer id = rentalService.create(request, userId);
		log.debug("Annonce créée (id={})", id);
		return rentalCreated(id);
	}

	/**
	 * Configure la liaison des données pour les formulaires multipart de création
	 * et de modification d’une annonce.
	 * Sans liste de propriétés autorisées, Spring utilise uniquement les paramètres
	 * du constructeur du DTO pour renseigner les champs du formulaire.
	 *
	 * @param binder mécanisme de liaison fourni par Spring MVC pour le formulaire courant
	 */
	@InitBinder({ "rentalCreateForm", "rentalUpdateForm" })
	void bindRentalForms(WebDataBinder binder) {
		log.info("Entrée dans RentalController.bindRentalForms");
		log.debug("Configuration de la liaison des données pour les formulaires multipart (formulaire={})", binder.getObjectName());
		binder.setDeclarativeBinding(true);
	}

	/**
	 * Crée une annonce pour {@code POST /api/rentals} à partir d’un formulaire
	 * {@code multipart/form-data}. L’image est stockée sur disque et son chemin
	 * est enregistré avec l’annonce. Si la création en base échoue, le contrôleur
	 * tente de supprimer le fichier.
	 *
	 * @param form champs texte validés avant l’enregistrement de l’image
	 * @param picture fichier JPEG, PNG ou GIF fourni dans la partie obligatoire {@code picture}
	 * @param userId identifiant du propriétaire authentifié
	 * @return réponse HTTP 201 avec le message de confirmation et l’URI de l’annonce dans {@code Location}
	 * @throws OwnerNotFoundException si le propriétaire est introuvable
	 * @throws ResponseStatusException avec le statut HTTP 400 si le fichier est vide ou de format non pris en charge
	 */
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiMessageResponse> createMultipart(
			@Valid @ModelAttribute("rentalCreateForm") RentalCreateRequest.Form form,
			@RequestParam("picture") MultipartFile picture, @AuthenticationPrincipal Integer userId) {
		log.info("Entrée dans RentalController.createMultipart");
		log.debug("Création d’annonce en multipart (ownerId={})", userId);
		String filename = pictureStorage.store(picture);
		
		// Url de l'image sera conservée en base
		String pictureUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/rentals/pictures/{filename}").buildAndExpand(filename).toUri().getRawPath();
		RentalCreateRequest request = new RentalCreateRequest(form.name(), form.surface(), form.price(),
				pictureUrl, form.description());
		Integer id;
		
		try {
			id = rentalService.create(request, userId);
		} catch (RuntimeException exception) {
			// Suppression de l'image si la création en base échoue.
			pictureStorage.discard(filename, exception);
			log.debug("Suppression de l'image (filename={})", filename);
			throw exception;
		}
		return rentalCreated(id);
	}

	/**
	 * Renvoie une image stockée pour {@code GET /api/rentals/pictures/{filename}}.
	 *
	 * @param filename nom généré lors du stockage, extension comprise
	 * @return réponse HTTP 200 avec l’image et son type MIME dans {@code Content-Type}
	 * @throws ResponseStatusException avec le statut HTTP 404 si le nom est invalide ou si le fichier est introuvable
	 */
	@GetMapping("/pictures/{filename}")
	public ResponseEntity<Resource> getPicture(@PathVariable("filename") String filename) {
		log.info("Entrée dans RentalController.getPicture");
		log.debug("Recherche d'une image stockée (filename={})", filename);
		return pictureStorage.find(filename)
				.map(picture -> ResponseEntity.ok().contentType(picture.mediaType()).body(picture.resource()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	/**
	 * Construit la réponse commune aux créations en JSON et en multipart.
	 *
	 * @param id identifiant de l’annonce créée
	 * @return réponse HTTP 201 avec le message de confirmation et l’URI de l’annonce dans {@code Location}
	 */
	private ResponseEntity<ApiMessageResponse> rentalCreated(Integer id) {
		log.info("Entrée dans RentalController.rentalCreated");
		log.debug("Réponse commune de création JSON/multipart (id={})", id);
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).body(new ApiMessageResponse("Rental created !"));
	}

	/**
	 * Met à jour une annonce à partir d’un corps JSON pour {@code PUT /api/rentals/{id}}.
	 * L’image existante est conservée.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request champs à mettre à jour
	 * @param userId  identifiant de l’utilisateur authentifié
	 * @return réponse HTTP 200 avec le message de confirmation
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@Operation(summary = "Modifier une annonce", description = "Modifie les informations de l’annonce en JSON ou en multipart. L’image est conservée.")
	@ApiResponse(responseCode = "200", description = "Annonce mise à jour", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré", content = @Content)
	@ApiResponse(responseCode = "403", description = "L’utilisateur n’est pas propriétaire de l’annonce", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "404", description = "Annonce introuvable", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@PutMapping("/{id}")
	public ResponseEntity<ApiMessageResponse> update(@PathVariable("id") Integer id,
			@Valid @RequestBody RentalUpdateRequest request,
			@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {
		log.info("Entrée dans RentalController.update");
		log.debug("Mise à jour de l’annonce (id={}, ownerId={})", id, userId);

		rentalService.update(id, request, userId);
		log.debug("Annonce mise à jour (id={})", id);
		return ResponseEntity.ok(new ApiMessageResponse("Rental updated !"));
	}

	/**
	 * Met à jour une annonce pour {@code PUT /api/rentals/{id}} à partir d’un
	 * formulaire {@code multipart/form-data}. L’image existante est conservée.
	 *
	 * @param id     identifiant de l’annonce
	 * @param form   nom, surface, prix et description à mettre à jour
	 * @param userId identifiant de l’utilisateur authentifié
	 * @return réponse HTTP 200 avec le message de confirmation
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiMessageResponse> updateMultipart(@PathVariable("id") Integer id,
			@Valid @ModelAttribute("rentalUpdateForm") RentalUpdateRequest form,
			@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {
		log.info("Entrée dans RentalController.updateMultipart");
		log.debug("Modification d’annonce en multipart (id={})", id);
		return update(id, form, userId);
	}
}
