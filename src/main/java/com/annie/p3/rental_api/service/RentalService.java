package com.annie.p3.rental_api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.annie.p3.rental_api.dto.RentalResponse;
import com.annie.p3.rental_api.dto.RentalUpdateRequest;
import com.annie.p3.rental_api.entity.Rental;
import com.annie.p3.rental_api.repository.RentalRepository;

/**
 * Gère les annonces de location : appelle le Repository et renvoie la DTO
 */
@Service
public class RentalService {

	private final RentalRepository rentalRepository;

	public RentalService(RentalRepository rentalRepository) {
		this.rentalRepository = rentalRepository;
	}

	// Liste des annonces
	public List<RentalResponse> findAll() {
		return rentalRepository.findAll().stream().map(RentalResponse::from).toList();
	}

	// Détail d'une annonce
	public Optional<RentalResponse> findById(Integer id) {
		return rentalRepository.findById(id).map(RentalResponse::from);
	}

	// création d'une annonce
	public boolean create(Rental rental) {
		try {
			rental.updateTimestamps();
			rentalRepository.save(rental);
			return true;
		} catch (Exception e) {
			// TODO: handle exception
			return false;
		}
	}

	// Mise à jour d'une annonce
	@Transactional
	public boolean update(Integer id, RentalUpdateRequest request) {
		
		Optional<Rental> rental = rentalRepository.findById(id);
		
		if (rental.isEmpty()) {
			return false;
		}

		rental.get().updateDetails(request.name(), request.surface(), request.price(), request.description());
		return true;
	}

}
