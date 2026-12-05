package com.annie.p3.rental_api.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.MessageCreateRequest;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.service.MessageService;

import jakarta.validation.Valid;

/**
 * Expose les routes REST de l'utilisateur
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

	/**
	 * service de gestion des messages
	 */
	private final MessageService messageService;

	/**
	 * Initialise le contrôleur
	 * 
	 * @param messageService service de gestion des messages
	 */
	public MessageController(MessageService messageService) {
		this.messageService = messageService;
	}

	/**
	 * Crée une message pour une annonce par l'utilisateur connecté
	 * {@code POST /api/message}.
	 *
	 * @param request données de l’annonce à enregistrer
	 * @return réponse HTTP 201 avec le message de confirmation et Uri de l'annonce
	 * @throws UserNotFoundException si le propriétaire est introuvable
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> send(@Valid @RequestBody MessageCreateRequest request,
			@AuthenticationPrincipal Integer userId) {

		Integer id = messageService.send(request, userId);

		// Uri de l'annonce crée
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();

		// Statut 200
		return ResponseEntity.created(location).body(new ApiMessageResponse("Message send with success !"));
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
}
