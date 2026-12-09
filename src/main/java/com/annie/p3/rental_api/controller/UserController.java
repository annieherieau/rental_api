package com.annie.p3.rental_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

/**
 * Expose les routes REST de l'utilisateur
 */
@Tag(name = "Utilisateurs")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {
	
	/**
	 * service de gestion de l'utilisateur
	 */
	private final UserService userService;
	
	/**
	 * Initialise le contrôleur avec le service d'authentification
	 * 
	 * @param userService service de gestion de l'utilisateur
	 */
	public UserController(UserService userService) {
		this.userService = userService;
	}
	
	/**
	 * Renvoie le profil utilisateur
	 * 
	 * @param id Identifiant de l'utilisateur
	 * @return statut 200 et le profil demandé
	 */
	@Operation(summary = "Consulter un profil",
			description = "Recherche le profil correspondant à l’identifiant fourni dans l’URL.")
	@ApiResponse(responseCode = "200", description = "Profil demandé", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "404", description = "Profil introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getUser(@PathVariable("id") Integer id) {
		log.info("Entrée dans UserController.getUser");
		log.debug("Recherche du profil (userId={})", id);
		return ResponseEntity.ok(userService.profile(id));
	}
}
