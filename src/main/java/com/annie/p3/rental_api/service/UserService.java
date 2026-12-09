package com.annie.p3.rental_api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.mapper.UserMapper;
import com.annie.p3.rental_api.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/** Charge les profils utilisateur et les convertit en réponses de l’API. */
@Service
@Transactional
@Slf4j
public class UserService {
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
	 * @param userRepository Repository des utilisateurs
	 * @param userMapper     Mapper des utilisateurs
	 */
	public UserService(UserRepository userRepository, UserMapper userMapper) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
	}

	/**
	 * Charge le profil d’un utilisateur.
	 *
	 * @param userId identifiant de l’utilisateur recherché
	 * @return profil de l’utilisateur
	 * @throws UserNotFoundException si l’utilisateur est introuvable
	 */
	@Transactional(readOnly = true)
	public UserResponse profile(Integer userId) {
		log.info("Entrée dans UserService.profile");
		UserEntity user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException(userId));
		UserResponse response = userMapper.toResponse(user);
		log.debug("Profil utilisateur (id={})", userId);
		return response;
	}

}
