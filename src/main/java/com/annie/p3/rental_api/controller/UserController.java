package com.annie.p3.rental_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.service.UserService;

/**
 * Expose les routes REST de l'utilisateur
 */
@RestController
@RequestMapping("/api/user")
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
	 * Renvoie le profil associé au jeton présenté par le client
	 * 
	 * @param userId Id de l'utilisateur connecté
	 * @return
	 */
	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getUser(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(userService.profile(id));
	}
}
