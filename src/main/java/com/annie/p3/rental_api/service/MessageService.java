package com.annie.p3.rental_api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.MessageCreateRequest;
import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.entity.MessageEntity;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.exception.UserNotFoundException;
import com.annie.p3.rental_api.mapper.MessageMapper;
import com.annie.p3.rental_api.repository.MessageRepository;
import com.annie.p3.rental_api.repository.RentalRepository;
import com.annie.p3.rental_api.repository.UserRepository;

@Service
@Transactional
public class MessageService {

	private final MessageRepository messageRepository;
	/** Repository utilisé pour lire et enregistrer les annonces. */
	private final RentalRepository rentalRepository;

	/** Repository utilisé pour rechercher le propriétaire d’une annonce. */
	private final UserRepository userRepository;

	private final MessageMapper messageMapper;

	/**
	 * Initialise le service.
	 *
	 * @param messageRepository
	 * @param rentalRepository
	 * @param messageMapper
	 * @param userRepository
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
	 * @return id identifiant de l'annonce
	 * @throws RentalNotFoundException si l'annonce est introuvable
	 */
	public Integer create(MessageCreateRequest request, Integer userId) {

		// recherche de l'annonce
		Integer rentalId = request.rentalId();
		RentalEntity rental = rentalRepository.findById(rentalId)
				.orElseThrow(() -> new RentalNotFoundException(rentalId));

		// création de l'entité et association avec le propriétaire
		UserEntity user = userRepository.getReferenceById(userId);
		MessageEntity message = messageMapper.toEntity(request, user, rental);

		// Enregistre l'annonce et renvoie son identifiant
		return messageRepository.save(message).getId();

	}

}
