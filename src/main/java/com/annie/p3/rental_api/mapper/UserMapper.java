/**
 * 
 */
package com.annie.p3.rental_api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
	@BeanMapping(ignoreByDefault = true)
	@Mapping(target = "name", source = "name")
	@Mapping(target = "email", source = "email")
	@Mapping(target = "password", ignore = true)
	UserEntity toEntity(RegisterRequest request);

	/**
	 * Convertit un Utilisateur en DTO pour les réponses de l’API.
	 * 
	 * @param user à convertir
	 * @return DTO de l'utilisateur
	 */
	@BeanMapping(ignoreByDefault = true)
	@Mapping(target = "id", source = "id")
	@Mapping(target = "name", source = "name")
	@Mapping(target = "email", source = "email")
	@Mapping(target = "createdAt", source = "createdAt")
	@Mapping(target = "updatedAt", source = "updatedAt")
	UserResponse toResponse(UserEntity user);

}
