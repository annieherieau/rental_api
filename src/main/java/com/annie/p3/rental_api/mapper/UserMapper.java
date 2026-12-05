/**
 * 
 */
package com.annie.p3.rental_api.mapper;

import org.mapstruct.Mapper;

import com.annie.p3.rental_api.dto.UserResponse;
import com.annie.p3.rental_api.dto.RegisterRequest;
import com.annie.p3.rental_api.entity.UserEntity;

/**
 * Convertit les utilisateurs en DTO de réponse et les demandes de création en
 * entités.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

	/**
	 * Convertit une requête d'inscription en Entité
	 * 
	 * @param request données de l'utilisateur (inscription)
	 * @return entité prête à être initialisée par le service
	 */
	UserEntity toEntity(RegisterRequest request);

	/**
	 * Convertit un Utilisateur en DTO pour les réponses de l’API.
	 * 
	 * @param user à convertir
	 * @return DTO de l'utilisateur
	 */
	UserResponse toResponse(UserEntity user);

}
