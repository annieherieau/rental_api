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
	 * Crée un message pour une annonce par l'utilisateur connecté
	 * {@code POST /api/messages}.
	 *
	 * @param request données du message à enregistrer
	 * @param userId identifiant de l’auteur authentifié
	 * @return réponse HTTP 201 avec le message de confirmation et Uri du message créé
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@PostMapping
	public ResponseEntity<ApiMessageResponse> send(@Valid @RequestBody MessageCreateRequest request,
			@AuthenticationPrincipal Integer userId) {

		Integer id = messageService.send(request, userId);

		// Uri du message créé
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();

		return ResponseEntity.created(location).body(new ApiMessageResponse("Message send with success !"));
	}

}
