package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.RentalCreateRequest;
import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.entity.RentalEntity;
import com.annie.p3.rental_api.mapper.RentalMapper;
import com.annie.p3.rental_api.repository.RentalRepository;

/**
 * Gère les annonces de location et délègue leur conversion à {@link RentalMapper}.
 */
@Service
public class RentalService {

	/**
	 * Repository utilisé pour lire et enregistrer les annonces.
	 */
	private final RentalRepository rentalRepository;

	/**
	 * Mapper utilisé pour convertir les annonces en DTO de réponse.
	 */
	private final RentalMapper rentalMapper;

	/**
	 * Initialise le service.
	 *
	 * @param rentalRepository dépôt des annonces de location
	 * @param rentalMapper mapper des annonces de location
	 */
	public RentalService(RentalRepository rentalRepository, RentalMapper rentalMapper) {
		this.rentalRepository = rentalRepository;
		this.rentalMapper = rentalMapper;
	}

	/**
	 * Charge toutes les annonces et les convertit en DTO de réponse.
	 *
	 * @return liste des annonces, vide si aucune annonce n’est enregistrée
	 */
	public List<RentalResponse> findAll() {
		return rentalMapper.toResponses(rentalRepository.findAll());
	}

	/**
	 * Recherche une annonce par son identifiant et la convertit en DTO de réponse.
	 *
	 * @param id identifiant de l’annonce
	 * @return DTO de l’annonce ou un {@link Optional} vide si elle est introuvable
	 */
	public Optional<RentalResponse> findById(Integer id) {
		return rentalRepository.findById(id).map(rentalMapper::toResponse);
	}

	/**
	 * Enregistre une annonce après avoir initialisé ses dates de création et de modification.
	 *
	 * @param request données de l’annonce à créer
	 * @return {@code true} si l’enregistrement réussit, {@code false} en cas
	 *         d’exception
	 */
	public boolean create(RentalCreateRequest request) {
		try {
			RentalEntity rental = rentalMapper.toEntity(request);
			rental.updateTimestamps();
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
