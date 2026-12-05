package com.annie.p3.rental_api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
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
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.exception.RentalAccessDeniedException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.service.RentalService;
import com.annie.p3.rental_api.service.RentalPictureStorage;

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

	/** Stockage des images envoyées avec les annonces. */
	private final RentalPictureStorage pictureStorage;

	/**
	 * Initialise le contrôleur avec le service de gestion des annonces.
	 * 
	 * @param rentalService service de gestion des annonces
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
	 * Crée une annonce à partir d’un corps JSON pour {@code POST /api/rentals}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws UserNotFoundException si le propriétaire est introuvable
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> create(@Valid @RequestBody RentalCreateRequest request,
			@AuthenticationPrincipal Integer userId) {

		return rentalCreated(rentalService.create(request, userId));
	}

	/** Lie uniquement les champs du constructeur du formulaire. */
	@InitBinder("rentalCreateForm")
	void bindRentalCreateForm(WebDataBinder binder) {
		binder.setDeclarativeBinding(true);
	}

	/**
	 * Crée une annonce à partir du formulaire multipart envoyé par Angular.
	 *
	 * @param form champs texte validés avant l’enregistrement de l’image
	 * @param picture fichier image fourni dans la partie {@code picture}
	 * @param userId identifiant du propriétaire authentifié
	 * @return réponse HTTP 201 avec l’URI de l’annonce
	 */
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiMessageResponse> createMultipart(
			@Valid @ModelAttribute("rentalCreateForm") RentalCreateRequest.Form form,
			@RequestParam("picture") MultipartFile picture, @AuthenticationPrincipal Integer userId) {
		String filename = pictureStorage.store(picture);
		// Un chemin relatif à l’origine passe par le même proxy Angular que les autres appels à l’API.
		String pictureUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/rentals/pictures/{filename}").buildAndExpand(filename).toUri().getRawPath();
		RentalCreateRequest request = new RentalCreateRequest(form.name(), form.surface(), form.price(),
				pictureUrl, form.description());
		Integer id;
		try {
			id = rentalService.create(request, userId);
		} catch (RuntimeException exception) {
			// Évite de laisser une image sur disque si la création en base échoue.
			pictureStorage.discard(filename, exception);
			throw exception;
		}
		return rentalCreated(id);
	}

	/** Sert une image stockée avec son type MIME ou renvoie HTTP 404. */
	@GetMapping("/pictures/{filename}")
	public ResponseEntity<Resource> getPicture(@PathVariable("filename") String filename) {
		return pictureStorage.find(filename)
				.map(picture -> ResponseEntity.ok().contentType(picture.mediaType()).body(picture.resource()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	/** Construit la réponse HTTP 201 commune aux deux formats de création. */
	private ResponseEntity<ApiMessageResponse> rentalCreated(Integer id) {
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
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
