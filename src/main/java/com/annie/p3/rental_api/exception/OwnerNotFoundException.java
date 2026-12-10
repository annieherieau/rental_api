/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 *  Signale que le propriétaire de l'annonce n'existe pas
 */
@SuppressWarnings("serial")
public class OwnerNotFoundException extends RuntimeException {

	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param id identifiant du propriétaire
	 */
	public OwnerNotFoundException(Integer id) {
        super("Owner not found with id " + id); 
	}

}
