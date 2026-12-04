package com.annie.p3.rental_api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.AuthException;
import com.annie.p3.rental_api.mapper.UserMapper;
import com.annie.p3.rental_api.repository.UserRepository;

/**
 * Gestion les actions d'authentification et délègue les conversions
 * à {@link UserMapper}.
 */
@Service
@Transactional
public class AuthService {
	
	/**
	 * 
	 */
	private final PasswordEncoder passwordEncoder;

	/**
	 * Repository utilisé pour lire et enregistrer les annonces.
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
	 * @param userMapper	 Mapper des utilisateurs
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
		// Vérifie si l'email est unique
		if (userRepository.findByEmail(request.email()).isPresent()) {
			throw new AuthException("Email allready exists");
		}
		
		// création de l'entité
		UserEntity user = userMapper.toEntity(request);
		
		// Hasher le mot de passe
		user.setPassword(passwordEncoder.encode(request.password()));
		
		// Enregistre l'utilisateur et renvoie son identifiant
		return userRepository.save(user).getId();
		
	}
	
}
