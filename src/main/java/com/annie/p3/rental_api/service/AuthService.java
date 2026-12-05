package com.annie.p3.rental_api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.LoginRequest;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.mapper.UserMapper;
import com.annie.p3.rental_api.repository.UserRepository;

/**
 * Gère l’inscription et vérifie les identifiants de connexion.
 * Délègue les conversions à {@link UserMapper}.
 */
@Service
@Transactional
public class AuthService {

	/**
	 * encodeur utilisé pour hacher et vérifier les mots de passe
	 */
	private final PasswordEncoder passwordEncoder;

	/**
	 * Repository  utilisé pour rechercher et enregistrer les utilisateurs.
	 */
	private final UserRepository userRepository;

	/**
	 * Mapper utilisé pour convertir les utilisateurs en DTO de réponse.
	 */
	private final UserMapper userMapper;

	/**
	 * Initialise le service.
	 * 
	 * @param userRepository Repository des utilisateurs
	 * @param userMapper     Mapper des utilisateurs
	 *  @param passwordEncoder encodeur utilisé pour hacher et vérifier les mots de passe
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
	 * @throws AuthException si l'email existe déjà
	 */
	public Integer register(RegisterRequest request) {
		// si l'email existe déjà
		if (userRepository.findByEmail(request.email()).isPresent()) {
			throw new AuthException("Email allready exists");
		}

		// création de l'entité
		UserEntity user = userMapper.toEntity(request);

		// Hasher le mot de passe
		user.setPassword(this.hashPassword(request.password()));

		// Enregistre l'utilisateur et renvoie son identifiant
		return userRepository.save(user).getId();

	}

	/**
	 * Vérifie les identifiants de connexion.
	 *
	 * @param request identifiants fournis par l’utilisateur
	 * @return identifiant du compte authentifié
	 * @throws AuthException si les identifiants sont incorrect
	 */
	public Integer login(LoginRequest request) {

		UserEntity user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new AuthException("Invalid credentials"));

		// Vérification du mot de passe
		boolean isValidPassword = this.isValidPassword(request.password(), user.getPassword());
		if (!isValidPassword) {
			throw new AuthException("Invalid credentials");
		}

		return user.getId();
	}

	/**
	 * Hashe un mot de passe avant enregistrement.
	 * 
	 * @param password mot de passe en clair
	 * @return hash du mot de passe
	 */
	private String hashPassword(String password) {
		return passwordEncoder.encode(password);
	}

	/**
	 * Vérifie que le mot de passe saisi correspond au hash enregistré
	 * 
	 * @param rawPassword  mot de passe saisi en clair
	 * @param storedPassword hash du mot de passe enregistré en bdd
	 * @return {@code true} si le mot de passe correspond
	 */
	private boolean isValidPassword(String rawPassword, String storedPassword) {
		return passwordEncoder.matches(rawPassword, storedPassword);
	}

}
