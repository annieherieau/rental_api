/**
 * 
 */
package com.annie.p3.rental_api.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.service.AuthService;

import jakarta.validation.Valid;

/**
 * Expose les routes REST d'authentification
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	/**
	 * Service auquel le contrôleur délègue les opérations d'authentification
	 */
	private final AuthService authService;

	/**
	 * Initialise le contrôleur avec le service d'authentification
	 * 
	 * @param authService service de gestion de l'authentification
	 */
	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	/**
	 * Renvoie une réponse HTTP 404 si une annonce n'existe pas
	 *
	 * @param exception exception contenant l’identifiant de l’annonce introuvable
	 * @return réponse HTTP 404 avec le message d’erreur
	 */
	@ExceptionHandler(AuthException.class)
	public ResponseEntity<ApiMessageResponse> handleAuth(AuthException exception) {
		return ResponseEntity.badRequest().body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Crée un nouvel utilisateur inscrit pour {@code POST /api/auth/register}.
	 * 
	 * @param request données de l'inscription
	 * @return réponse HTTP 201 avec le message de confirmation et Uri du profil
	 * @throws AuthException si l'email existe déjà
	 */
	@PostMapping("/register")
	public ResponseEntity<ApiMessageResponse> register(@Valid @RequestBody RegisterRequest request) {
		Integer id = authService.register(request);

		// Uri de l'annonce crée
		URI location = ServletUriComponentsBuilder
				.fromPath("api/user/{id}")
				.buildAndExpand(id).toUri();

		// Statut 201 + Uri
		return ResponseEntity.created(location)
				.body(new ApiMessageResponse("Rental created !"));
	}

	@PostMapping("/login")
	public ResponseEntity<Void> login() {
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/me")
	public ResponseEntity<Void> me() {
		return ResponseEntity.noContent().build();
	}

}
