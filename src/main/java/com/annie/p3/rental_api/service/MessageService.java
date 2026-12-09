package com.annie.p3.rental_api.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.MessageCreateRequest;
import com.annie.p3.rental_api.entity.MessageEntity;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.mapper.MessageMapper;
import com.annie.p3.rental_api.repository.MessageRepository;
import com.annie.p3.rental_api.repository.RentalRepository;
import com.annie.p3.rental_api.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/** Enregistre les messages envoyés par les utilisateurs sur les annonces. */
@Service
@Transactional
@Slf4j
public class MessageService {

	/** Repository utilisé pour gérer message sur les annonce. */
	private final MessageRepository messageRepository;

	/** Rository utilisé pour gérer les annonces */
	private final RentalRepository rentalRepository;

	/** Repository utilisé pour obtenir une référence à l’auteur du message . */
	private final UserRepository userRepository;

	/** Mapping des messages */
	private final MessageMapper messageMapper;

	/**
	 * Initialise le service.
	 *
	 * @param messageRepository Repository utilisé pour gérer message sur les
	 *                          annonce
	 * @param rentalRepository  Repository utilisé pour gérer les annonces
	 * @param messageMapper     Mapping des messages
	 * @param userRepository    Repository utilisé pour rechercher le propriétaire
	 *                          d’une annonce
	 */
	public MessageService(MessageRepository messageRepository, RentalRepository rentalRepository,
			MessageMapper messageMapper, UserRepository userRepository) {
		this.messageRepository = messageRepository;
		this.rentalRepository = rentalRepository;
		this.userRepository = userRepository;
		this.messageMapper = messageMapper;
	}

	/**
	 * Enregistre un message pour une annonce par l'utilisateur connecté
	 *
	 * @param request données du message
	 * @param userId  Identifiant de l'utilisateur
	 * @return id identifiant du message
	 * @throws RentalNotFoundException si l'annonce est introuvable
	 */
	public Integer send(MessageCreateRequest request, Integer userId) {
		log.info("Entrée dans MessageService.send");
		log.debug("Envoi d'un message sur une annonce");
		log.debug("Recherche de l’annonce (rentalId={})", request.rentalId());

		// recherche de l'annonce
		Integer rentalId = request.rentalId();
		RentalEntity rental = rentalRepository.findById(rentalId)
				.orElseThrow(() -> new RentalNotFoundException(rentalId));

		// création de l'entité et association avec l'utilisateur
		log.debug("Recherche de l'auteur de l’annonce (authorId={})", userId);
		UserEntity author = userRepository.getReferenceById(userId);

		return Optional.of(request)
				.map(messageRequest -> messageMapper.toEntity(messageRequest, author, rental))
				.map(messageRepository::save)
				.map(MessageEntity::getId)
				.orElseThrow(() -> new IllegalStateException(
						"Message creation did not produce a message ID"));

	}

}
