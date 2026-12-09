package com.annie.p3.rental_api.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.MessageCreateRequest;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.service.MessageService;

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
 * Expose les routes REST de l'utilisateur
 */
@Tag(name = "Messages")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/messages")
@Slf4j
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
	@Operation(summary = "Envoyer un message",
			description = "Enregistre le message de l’utilisateur authentifié pour l’annonce désignée par rental_id.")
	@ApiResponse(responseCode = "201", description = "Message enregistré", useReturnTypeSchema = true,
			headers = @Header(name = "Location", description = "URI du message créé", schema = @Schema(type = "string")))
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "404", description = "Annonce introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@PostMapping
	public ResponseEntity<ApiMessageResponse> send(@Valid @RequestBody MessageCreateRequest request,
			@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {
		log.info("Entrée dans MessageController.send");
		log.debug("Traitement de l’envoi du message (userId={})", userId);

		Integer id = messageService.send(request, userId);
		log.debug("Message enregistré (id={})", id);

		// Uri du message créé
		URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();

		return ResponseEntity.created(location).body(new ApiMessageResponse("Message send with success !"));
	}

}
