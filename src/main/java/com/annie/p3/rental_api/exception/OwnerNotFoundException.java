/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 *  Signale que l'utilisateur n'existe pas
 */
@SuppressWarnings("serial")
public class OwnerNotFoundException extends RuntimeException {

	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param id identifiant de l'utilisateur
	 */
	public OwnerNotFoundException(Integer id) {
        super("Owner not found with id " + id); 
	}

}
