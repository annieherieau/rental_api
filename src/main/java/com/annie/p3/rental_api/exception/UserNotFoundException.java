/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 *  Signale que l'utilisateur n'existe pas
 */
@SuppressWarnings("serial")
public class UserNotFoundException extends RuntimeException {

	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param id identifiant de l'utilisateur
	 */
	public UserNotFoundException(Integer id) {
        super("User not found with id " + id); 
	}

}
