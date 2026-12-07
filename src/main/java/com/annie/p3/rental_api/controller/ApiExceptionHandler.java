package com.annie.p3.rental_api.controller;

import java.util.Arrays;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.exception.EmailAlreadyExistsException;
import com.annie.p3.rental_api.exception.OwnerNotFoundException;
import com.annie.p3.rental_api.exception.RentalAccessDeniedException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.exception.UserNotFoundException;

import lombok.extern.slf4j.Slf4j;

/** Convertit les erreurs communes des contrôleurs REST en réponses HTTP. */
@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

	/** Initialise le gestionnaire commun des erreurs REST. */
	public ApiExceptionHandler() {
	}

	/**
	 * Renvoie une réponse HTTP 500 avec un message générique en cas d’erreur
	 * d’accès à la base.
	 *
	 * @param exception erreur d’accès à la base
	 * @return réponse HTTP 500 avec un message générique
	 */
	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ApiMessageResponse> handleDataAccess(DataAccessException exception) {
		// Les messages du pilote peuvent contenir des valeurs issues de la requête.
		log.error("Database operation failed (type={}, cause={}, trace={})",
				exception.getClass().getSimpleName(), exception.getMostSpecificCause().getClass().getSimpleName(),
				Arrays.toString(exception.getStackTrace()));
		return ResponseEntity.internalServerError().body(new ApiMessageResponse("Database operation failed"));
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

	/**
	 * Signale qu’une partie obligatoire du formulaire multipart est absente.
	 *
	 * @param exception erreur contenant le nom de la partie manquante
	 * @return réponse HTTP 400 avec le nom de la partie manquante
	 */
	@ExceptionHandler(MissingServletRequestPartException.class)
	public ResponseEntity<ApiMessageResponse> handleMissingPicture(MissingServletRequestPartException exception) {
		return ResponseEntity.badRequest()
				.body(new ApiMessageResponse("Missing required multipart part: " + exception.getRequestPartName()));
	}

	/**
	 * Signale un dépassement de la taille autorisée pour un envoi multipart.
	 *
	 * @param exception erreur levée pendant la lecture de la requête multipart
	 * @return réponse HTTP 413 avec un message générique
	 */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiMessageResponse> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
		return ResponseEntity.status(exception.getStatusCode())
				.body(new ApiMessageResponse("Multipart upload exceeds the allowed size"));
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
	 * Renvoie une réponse HTTP 404 pour un utilisateur inexistant.
	 *
	 * @param exception exception signalant un utilisateur inexistant
	 * @return réponse HTTP 404 avec le message d’erreur
	 */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiMessageResponse> handleUserNotFound(UserNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 401 si les identifiants sont incorrects
	 *
	 * @param exception erreur levée lors de l’inscription ou de la connexion
	 * @return réponse HTTP 401 avec le message d’erreur
	 */
	@ExceptionHandler(AuthException.class)
	public ResponseEntity<ApiMessageResponse> handleAuth(AuthException exception) {
		log.debug("Login denied");
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Renvoie une réponse HTTP 409 si l'email existe déjà
	 *
	 * @param exception erreur levée lors de l’inscription
	 * @return réponse HTTP 409 avec le message d’erreur
	 */
	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ApiMessageResponse> handleEmailAlreadyExists(EmailAlreadyExistsException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiMessageResponse(exception.getMessage()));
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
		log.debug("Rental update denied");
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiMessageResponse(exception.getMessage()));
	}
}
