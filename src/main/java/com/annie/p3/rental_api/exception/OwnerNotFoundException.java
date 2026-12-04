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
	 * @param ownerId identifiant du propriétaire
	 */
	public OwnerNotFoundException(Integer ownerId) {
        super("Owner not found with id " + ownerId); 
	}

}
