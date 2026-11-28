package com.annie.p3.rental_api.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;

/**
 * Convertit les annonces en DTO de réponse et les demandes de création en entités.
 */
@Mapper(componentModel = "spring")
public interface RentalMapper {

    /**
     * Convertit une annonce en DTO pour les réponses de l’API.
     *
     * @param rental annonce à convertir
     * @return DTO de l’annonce
     */
    @Mapping(source = "owner.id", target = "ownerId")
    RentalResponse toResponse(RentalEntity rental);

    /**
     * Convertit les annonces en DTO dans l’ordre de la liste.
     * Mapper une collection {@code List<T>}
     *
     * @param rentals annonces à convertir
     * @return liste des DTO de réponse
     */
    List<RentalResponse> toResponses(List<RentalEntity> rentals);

    /**
     * Construit une nouvelle entité à partir de 2 objets :
     * - la requête contenant les données de création 
     * - l'utilisateur propriétaire retrouvé grâce à son identifiant
     *
     * @param request données de l’annonce
     * @param owner propriétaire de l’annonce
     * @return entité prête à être initialisée par le service
     */
    @Mapping(source = "request.name", target = "name")
    @Mapping(source = "owner", target = "owner")
    RentalEntity toEntity(RentalCreateRequest request, UserEntity owner);
}
