package com.annie.p3.rental_api.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.LoginRequest;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.exception.EmailAlreadyExistsException;
import com.annie.p3.rental_api.mapper.UserMapper;
import com.annie.p3.rental_api.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Gère l’inscription et vérifie les identifiants de connexion.
 * Délègue les conversions à {@link UserMapper}.
 */
@Service
@Transactional
@Slf4j
public class AuthService {

	/**
	 * encodeur utilisé pour hacher et vérifier les mots de passe
	 */
	private final PasswordEncoder passwordEncoder;

	/**
	 * Repository utilisé pour rechercher et enregistrer les utilisateurs.
	 */
	private final UserRepository userRepository;

	/**
	 * Mapper utilisé pour convertir les utilisateurs en DTO de réponse.
	 */
	private final UserMapper userMapper;

	/**
	 * Initialise le service.
	 * 
	 * @param userRepository  Repository des utilisateurs
	 * @param userMapper      Mapper des utilisateurs
	 * @param passwordEncoder encodeur utilisé pour hacher et vérifier les mots de
	 *                        passe
	 */
	public AuthService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Enregistre l'utilisateur après inscription
	 * 
	 * @param request données de l'utilisateur à créer
	 * @return id identifiant de l'utilisateur créé
	 * @throws EmailAlreadyExistsException si l'email existe déjà
	 */
	public Integer register(RegisterRequest request) {
		log.info("Entrée dans AuthService.register");
		log.debug("Inscription d'un nouvel utilisateur");
		log.debug("Vérification de l'existance de l'email");
		// si l'email existe déjà
		if (userRepository.existsByEmail(request.email())) {
			log.debug("Echec de l'inscription");
			throw new EmailAlreadyExistsException();
		}
		log.debug("Enregistrement de l'utilisateur en base de données");
		return Optional.of(request)
				// création de l'entité
				.map(userMapper::toEntity)
				// Hasher le mot de passe
				.map(user -> {
					user.setPassword(hashPassword(request.password()));
					return user;
				})
				// Enregistre l'utilisateur
				.map(userRepository::save)
				// renvoi de l'identifiant
				.map(UserEntity::getId)
				.orElseThrow(() -> new IllegalStateException(
						"Registration did not produce a user ID"));
	}

	/**
	 * Renvoie l’identifiant de l’utilisateur si ses identifiants sont
	 * corrects.
	 *
	 * @param request identifiants fournis par l’utilisateur
	 * @return identifiant du compte authentifié
	 * @throws AuthException si les identifiants sont incorrect
	 */
	public Integer login(LoginRequest request) {
		log.info("Entrée dans AuthService.login");
		log.debug("Recherche du compte pour l’authentification");

		return userRepository.findPasswordByEmail(request.email())
				.filter(credentials -> isValidPassword(request.password(), credentials.getPassword()))
				.map(UserRepository.LoginCredentials::getId)
				.orElseThrow(() -> new AuthException("Invalid credentials"));
	}

	/**
	 * Hashe un mot de passe avant enregistrement.
	 * 
	 * @param password mot de passe en clair
	 * @return hash du mot de passe
	 */
	private String hashPassword(String password) {
		log.info("Entrée dans AuthService.hashPassword");
		log.debug("Encodage du mot de passe du compte");
		return passwordEncoder.encode(password);
	}

	/**
	 * Vérifie que le mot de passe saisi correspond au hash enregistré
	 * 
	 * @param rawPassword    mot de passe saisi en clair
	 * @param storedPassword hash du mot de passe enregistré en bdd
	 * @return {@code true} si le mot de passe correspond
	 */
	private boolean isValidPassword(String rawPassword, String storedPassword) {
		log.info("Entrée dans AuthService.isValidPassword");
		log.debug("Comparaison des identifiants");
		return passwordEncoder.matches(rawPassword, storedPassword);
	}

}
