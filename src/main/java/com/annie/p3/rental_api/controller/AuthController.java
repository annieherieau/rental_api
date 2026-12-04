/**
 * 
 */
package com.annie.p3.rental_api.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.LoginRequest;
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
	 * Renvoie une réponse HTTP 401 si les identifiants sont incorrects
	 *
	 * @param erreur levée lors de l’inscription ou de la connexion
	 * @return réponse HTTP 401 avec le message d’erreur
	 */
	@ExceptionHandler(AuthException.class)
	public ResponseEntity<ApiMessageResponse> handleAuth(AuthException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiMessageResponse(exception.getMessage()));
	}

	/**
	 * Crée un nouvel utilisateur inscrit pour {@code POST /api/auth/register}.
	 * 
	 * @param request données de l'inscription
	 * @return réponse HTTP 201 avec Uri du profil et le token
	 * @throws AuthException si l'email existe déjà
	 */
	@PostMapping("/register")
	public ResponseEntity<ApiMessageResponse> register(@Valid @RequestBody RegisterRequest request) {
		Integer id = authService.register(request);

		// Construit l’URI du compte créé
		URI location = ServletUriComponentsBuilder
				.fromPath("api/user/{id}")
				.buildAndExpand(id).toUri();

		// Statut 201 + Uri
		// TODO: renvoyer du token
		return ResponseEntity.created(location)
				.body(new ApiMessageResponse("User account created !"));
	}

	/**
	 * Vérifie les identifiants envoyés à {@code POST /api/auth/login}.
	 *
	 * @param request identifiants de connexion
	 * @return réponse HTTP 200 + le token
	 */
	@PostMapping("/login")
	public ResponseEntity<ApiMessageResponse> login(@Valid @RequestBody LoginRequest request) {
		authService.login(request);
		// TODO: renvoyer du token
		return ResponseEntity.noContent().build();
	}

	// TODO Renvoyer le profil de l’utilisateur authentifié.
	@PostMapping("/me")
	public ResponseEntity<Void> me() {
		return ResponseEntity.noContent().build();
	}

}
