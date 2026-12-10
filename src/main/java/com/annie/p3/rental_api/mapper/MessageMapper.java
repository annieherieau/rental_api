package com.annie.p3.rental_api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.annie.p3.rental_api.dto.MessageCreateRequest;
import com.annie.p3.rental_api.entity.MessageEntity;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;

/**
 * Convertit les requêtes de création de messages en entités.
 */
@Mapper(componentModel = "spring")
public interface MessageMapper {

	/**
	 * Construit un message à partir de la requête et des entités chargées par le
	 * service.
	 *
	 * @param request données du message
	 * @param user    auteur authentifié
	 * @param rental  annonce concernée
	 * @return message prêt à être enregistré
	 */
	@BeanMapping(ignoreByDefault = true)
	@Mapping(target = "message", source = "request.message")
	@Mapping(target = "user", source = "user")
	@Mapping(target = "rental", source = "rental")
	MessageEntity toEntity(MessageCreateRequest request, UserEntity user, RentalEntity rental);

}
