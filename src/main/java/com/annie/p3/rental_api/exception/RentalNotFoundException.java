/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 * 
 */
public class RentalNotFoundException extends RuntimeException {

	/**
	 * 
	 * @param rentalId Identifiant de l'annonce
	 */
	public RentalNotFoundException(Integer rentalId) {
        super("Rental not found with id " + rentalId); 
	}

}
