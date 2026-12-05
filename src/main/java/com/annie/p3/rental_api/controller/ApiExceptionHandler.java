package com.annie.p3.rental_api.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.exception.UserNotFoundException;

/** Convertit les erreurs communes des contrôleurs REST en réponses HTTP. */
@RestControllerAdvice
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
}
