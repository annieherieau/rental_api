package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.entity.UserEntity;
import com.annie.p3.rental_api.mapper.RentalMapper;
import com.annie.p3.rental_api.repository.RentalRepository;
import com.annie.p3.rental_api.repository.UserRepository;

/**
 * Gère les annonces de location et délègue leur conversion à {@link RentalMapper}.
 */
@Service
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
	 * @param userRepository Repository des utilisateurs
	 * @param rentalMapper mapper des annonces de location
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
	 * @return DTO de l’annonce ou un {@link Optional} vide si elle est introuvable
	 */
	@Transactional(readOnly = true)
	public Optional<RentalResponse> findById(Integer id) {
		return rentalRepository.findById(id).map(rentalMapper::toResponse);
	}

	/**
	 * Enregistre une annonce après avoir initialisé ses dates de création et de modification.
	 *
	 * @param request données de l’annonce à créer
	 * @return {@code true} si l’enregistrement réussit, {@code false} si le
	 *         propriétaire est introuvable ou si l’enregistrement échoue
	 */
	// TODO: @Transactional + refacto ??
	public boolean create(RentalCreateRequest request) {
		try {
			
			// recherche du propriétaire à partir de son identifiant contenu dans la requête
			Optional<UserEntity> owner = userRepository.findById(request.ownerId());
			if (owner.isEmpty()) {
				return false;
			}

			// création de l'entité et association avec le propriétaire
			RentalEntity rental = rentalMapper.toEntity(request, owner.get());
			// mise à jour des dates
			rental.updateTimestamps();
			// Enregistrement de l'annonce
			rentalRepository.save(rental);
			return true;
		} catch (Exception e) {
			// TODO: handle exception
			return false;
		}
	}

	/**
	 * Modifie les champs de l’annonce et actualise sa date de modification.
	 *
	 * @param id      identifiant de l’annonce
	 * @param request valeurs des champs à modifier
	 * @return {@code true} si l’annonce a été mise à jour, {@code false} si elle
	 *         est introuvable
	 */
	@Transactional
	public boolean update(Integer id, RentalUpdateRequest request) {

		Optional<RentalEntity> rental = rentalRepository.findById(id);

		if (rental.isEmpty()) {
			return false;
		}

		rental.get().updateDetails(request.name(), request.surface(), request.price(), request.description());
		return true;
	}

}
