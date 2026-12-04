/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 * Signale que l'annonce n'existe pas
 */
@SuppressWarnings("serial")
public class RentalNotFoundException extends RuntimeException {

	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param rentalId Identifiant de l'annonce
	 */
	public RentalNotFoundException(Integer rentalId) {
        super("Rental not found with id " + rentalId); 
	}

}
