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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.annie.p3.rental_api.dto.ApiMessageResponse;
import com.annie.p3.rental_api.dto.LoginRequest;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.dto.TokenResponse;
import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.exception.EmailAlreadyExistsException;
import com.annie.p3.rental_api.service.AuthService;
import com.annie.p3.rental_api.service.JwtService;
import com.annie.p3.rental_api.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

/**
 * Expose les routes REST d'authentification
 */
@Tag(name = "Authentification")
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
	@Operation(summary = "Créer un compte",
			description = "Crée un compte et renvoie un jeton JWT.")
	@ApiResponse(responseCode = "201", description = "Compte créé et jeton émis", useReturnTypeSchema = true,
			headers = @Header(name = "Location", description = "URI du profil du compte", schema = @Schema(type = "string")))
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "409", description = "Adresse e-mail déjà utilisée",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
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
	@Operation(summary = "Se connecter",
			description = "Vérifie les identifiants et renvoie un jeton JWT.")
	@ApiResponse(responseCode = "200", description = "Jeton émis", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Corps de requête invalide",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "401", description = "Identifiants incorrects",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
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
	@Operation(summary = "Consulter son profil",
			description = "Renvoie le profil associé au jeton JWT.",
			security = @SecurityRequirement(name = "bearerAuth"))
	@ApiResponse(responseCode = "200", description = "Profil de l’utilisateur authentifié", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré",
			content = @Content)
	@ApiResponse(responseCode = "404", description = "Profil introuvable",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@ApiResponse(responseCode = "500", description = "Erreur d’accès à la base de données",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiMessageResponse.class)))
	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(@Parameter(hidden = true) @AuthenticationPrincipal Integer userId) {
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
