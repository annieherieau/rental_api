package com.annie.p3.rental_api.exception;

/**
 * Signale que l'utilisateur n'a pas les droits sur cette annonce
 */
@SuppressWarnings("serial")
public class RentalAccessDeniedException extends RuntimeException{

	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param message
	 */
	public RentalAccessDeniedException(String rentalId) {
		super("Rental not found with id " + rentalId);

	}

}
