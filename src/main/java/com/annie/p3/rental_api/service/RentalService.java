package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Objects;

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

/**
 * Gère les annonces de location et délègue leur conversion à
 * {@link RentalMapper}.
 */
@Service
@Transactional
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
		return rentalMapper.toResponses(rentalRepository.findAll());
	}

	/**
	 * Recherche une annonce par son identifiant et la convertit en DTO de réponse.
	 *
	 * @param id identifiant de l’annonce
	 * @return DTO de l’annonce
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 */
	@Transactional(readOnly = true)
	public RentalResponse findById(Integer id) {
		RentalEntity rental = rentalRepository.findById(id)
				.orElseThrow(() -> new RentalNotFoundException(id));
		return rentalMapper.toResponse(rental);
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

		// recherche du propriétaire (utilisateur authentifié)
		if (!userRepository.existsById(ownerId)) {
			throw new OwnerNotFoundException(ownerId);
		}

		// création de l'entité et association avec le propriétaire
		UserEntity owner = userRepository.getReferenceById(ownerId);
		RentalEntity rental = rentalMapper.toEntity(request, owner);

		// Enregistre l'annonce et renvoie son identifiant
		return rentalRepository.save(rental).getId();

	}

	/**
	 * Modifie les champs de l’annonce et actualise sa date de modification.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request valeurs des champs à modifier
	 * @param ownerId pour l’identifiant de l’utilisateur authentifié
	 * @throws RentalNotFoundException si l’annonce est introuvable
	 * 		et RentalAccessDeniedException pour le refus lorsque cet utilisateur n’est pas propriétaire
	 */
	@Transactional
	public void update(Integer id, RentalUpdateRequest request, Integer ownerId) {

		RentalEntity rental = rentalRepository.findById(id)
				.orElseThrow(() -> new RentalNotFoundException(id));

		// Compare les valeurs des identifiants du compte authentifié et du propriétaire.
		if (!Objects.equals(ownerId, rental.getOwner().getId())) {
			throw new RentalAccessDeniedException("You do not have permission to update this rental.");
		}

		rental.updateDetails(request.name(), request.surface(), request.price(), request.description());

	}

}
