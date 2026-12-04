/**
 * 
 */
package com.annie.p3.rental_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.HeadersBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annie.p3.rental_api.dto.ApiMessageResponse;

/**
 * Expose les routes REST d'authentification
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@PostMapping("/register")
	public ResponseEntity<Void> register() {
	    return ResponseEntity.noContent().build();
	}
	
	@PostMapping("/login")
	public ResponseEntity<Void> login() {
	    return ResponseEntity.noContent().build();
	}
	

}
