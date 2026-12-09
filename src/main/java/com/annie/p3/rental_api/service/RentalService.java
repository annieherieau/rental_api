package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.exception.OwnerNotFoundException;
import com.annie.p3.rental_api.exception.RentalAccessDeniedException;
import com.annie.p3.rental_api.exception.RentalNotFoundException;
import com.annie.p3.rental_api.mapper.RentalMapper;
import com.annie.p3.rental_api.repository.RentalRepository;
import com.annie.p3.rental_api.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Gère les annonces de location et délègue leur conversion à
 * {@link RentalMapper}.
 */
@Service
@Transactional
@Slf4j
public class RentalService {

	/**
	 * Repository utilisé pour lire et enregistrer les annonces.
	 */
	private final RentalRepository rentalRepository;

	/** Repository utilisé pour rechercher le propriétaire d’une annonce. */
	private final UserRepository userRepository;

	/**
	 * Mapper utilisé pour convertir les annonces en DTO de réponse.
	 */
	private final RentalMapper rentalMapper;

	/**
	 * Initialise le service.
	 *
	 * @param rentalRepository Repository des annonces de location
	 * @param userRepository   Repository des utilisateurs
	 * @param rentalMapper     mapper des annonces de location
	 */
	public RentalService(RentalRepository rentalRepository, UserRepository userRepository, RentalMapper rentalMapper) {
		this.rentalRepository = rentalRepository;
		this.userRepository = userRepository;
		this.rentalMapper = rentalMapper;
	}

	/**
	 * Charge toutes les annonces et les convertit en DTO de réponse.
	 *
	 * @return liste des annonces, vide si aucune annonce n’est enregistrée
	 */
	@Transactional(readOnly = true)
	public List<RentalResponse> findAll() {
		log.info("Entrée dans RentalService.findAll");
		log.debug("Chargement des annonces");
		return rentalMapper.toResponses(rentalRepository.findAll());
	}

	/**
	 * Recherche une annonce et la convertit en DTO de réponse.
	 *
	 * @param id identifiant de l’annonce
	 * @return DTO de l’annonce
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@Transactional(readOnly = true)
	public RentalResponse findById(Integer id) {
		log.info("Entrée dans RentalService.findById");
		log.debug("Recherche de l’annonce (id={})", id);
		return rentalRepository.findById(id)
				.map(rentalMapper::toResponse)
				.orElseThrow(() -> new RentalNotFoundException(id));
	}

	/**
	 * Enregistre une annonce après avoir vérifié l’existence du propriétaire
	 *
	 * @param request données de l’annonce à créer
	 * @param ownerId Identifiant du propriétaire (utilisateur authentifié)
	 * @return id identifiant de l'annonce créée
	 * @throws OwnerNotFoundException si le propriétaire est introuvable
	 */
	public Integer create(RentalCreateRequest request, Integer ownerId) {
		log.info("Entrée dans RentalService.create");
		log.debug("Vérification de l’existence du propriétaire (ownerId={})", ownerId);

		// recherche du propriétaire (utilisateur authentifié)
		if (!userRepository.existsById(ownerId)) {
			throw new OwnerNotFoundException(ownerId);
		}

		// création de l'entité et association avec le propriétaire
		UserEntity owner = userRepository.getReferenceById(ownerId);
		log.debug("Enregistrement de l'annonce", ownerId);
		return Optional.of(request)
				.map(rentalRequest -> rentalMapper.toEntity(rentalRequest, owner))
				.map(rentalRepository::save)
				.map(RentalEntity::getId)
				.orElseThrow(() -> new IllegalStateException(
						"Rental creation did not produce a rental ID"));

	}

	/**
	 * Modifie les champs de l’annonce et actualise sa date de modification.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request valeurs des champs à modifier
	 * @param ownerId pour l’identifiant de l’utilisateur authentifié
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 *                                 et RentalAccessDeniedException pour le refus
	 *                                 lorsque cet utilisateur n’est pas
	 *                                 propriétaire
	 */
	@Transactional
	public void update(Integer id, RentalUpdateRequest request, Integer userId) {
		log.info("Entrée dans RentalService.update");

		log.debug("Recherche de l’annonce (id={})", id);
		RentalEntity rental = rentalRepository.findById(id)
				.orElseThrow(() -> new RentalNotFoundException(id));

		// Vérifie le owner
		Integer ownerId = rental.getOwner().getId();
		log.debug("Vérification du propriétaire de l’annonce (ownerId={})", ownerId);
		if (!Objects.equals(userId, ownerId)) {
			log.debug("L'utilisateur courant n'est pas le propriétaire de l'annonce");
			throw new RentalAccessDeniedException(
					"You do not have permission to update this rental.");
		}

		rental.updateDetails(request.name(), request.surface(), request.price(), request.description());

	}

}
