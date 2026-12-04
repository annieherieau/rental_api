/**
 * 
 */
package com.annie.p3.rental_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configure les règles d’accès à l’API
 */
@Configuration
@EnableWebSecurity
public class ApiSecurityConfig {

	/**
	 * Définit les autorisations sur les pages
	 * 
	 * @param http configuration de la sécurité HTTP
	 * @return chaîne de filtres de sécurité de l’API
	 * @throws Exception  si la construction de la chaîne échoue
	 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// Désactive la protection CSRF
		http.csrf(csrf -> csrf.disable());
		
		http.authorizeHttpRequests(authorize -> authorize
				// Accès public sans authentification
				.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login")
				.permitAll()
				 //utilisateur  pour toutes les autres routes
				.anyRequest()
				.authenticated())
				;

		return http.build();
	}
	
	/**
	 * Renvoie l’encodeur BCrypt pour les mots de passe (hash et vérification)
	 * 
	 * @return encodeur BCrypt
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	/**
	 * Crée un utilisateur en mémoire pour tester l’authentification.
	 * 
	 * @param encoder encodeur utilisé pour hacher le mot de passe
	 * @return service qui charge l’utilisateur en mémoire
	 */
	@Bean
	UserDetailsService userDetailsService(PasswordEncoder encoder) {
		String password = encoder.encode("password");
		UserDetails user = User.withUsername("user").password(password).build();
		return new InMemoryUserDetailsManager(user);
	}

}
