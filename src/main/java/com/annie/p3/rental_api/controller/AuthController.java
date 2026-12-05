/**
 * 
 */
package com.annie.p3.rental_api.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.LoginRequest;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.TokenResponse;
import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.exception.EmailAlreadyExistsException;
import com.annie.p3.rental_api.service.AuthService;
import com.annie.p3.rental_api.service.JwtService;
import com.annie.p3.rental_api.service.UserService;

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
	 * Service de gestion des jetons (Token) JWT
	 */
	private final JwtService jwtService;

	private final UserService userService;

	/**
	 * Initialise le contrôleur avec le service d'authentification
	 * 
	 * @param authService service de gestion de l'authentification
	 * @param jwtService  service de signature des jetons
	 * @param userService service de consultation des profils
	 */
	public AuthController(AuthService authService, JwtService jwtService, UserService userService) {
		this.authService = authService;
		this.jwtService = jwtService;
		this.userService = userService;
	}

	/**
	 * Crée un nouvel utilisateur inscrit pour {@code POST /api/auth/register}.
	 * 
	 * @param request données de l'inscription
	 * @return réponse HTTP 201 avec Uri du profil et le token
	 * @throws EmailAlreadyExistsException si l'email existe déjà
	 */
	@PostMapping("/register")
	public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
		Integer id = authService.register(request);

		// Construit l’URI du compte créé
		URI location = ServletUriComponentsBuilder.fromPath("/api/auth/me").build().toUri();

		return ResponseEntity.created(location).body(new TokenResponse(jwtService.generateToken(id)));
	}

	/**
	 * Vérifie les identifiants envoyés à {@code POST /api/auth/login}.
	 *
	 * @param request identifiants de connexion
	 * @return réponse HTTP 200 + le token
	 */
	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		Integer id = authService.login(request);
		return ResponseEntity.ok(new TokenResponse(jwtService.generateToken(id)));
	}

	/**
	 * Renvoie le profil associé au jeton présenté par le client
	 * 
	 * @param userId Id de l'utilisateur connecté
	 * @return réponse HTTP 200 avec les données de l'utilisateur associé au jeton
	 */
	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Integer userId) {
		return ResponseEntity.ok(userService.profile(userId));
	}
	
	
	/**
	 * Renvoie une réponse HTTP 401 si les identifiants sont incorrects
	 *
	 * @param exception erreur levée lors de l’inscription ou de la connexion
	 * @return réponse HTTP 401 avec le message d’erreur
	 */
	@ExceptionHandler(AuthException.class)
	public ResponseEntity<ApiMessageResponse> handleAuth(AuthException exception) {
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
}
