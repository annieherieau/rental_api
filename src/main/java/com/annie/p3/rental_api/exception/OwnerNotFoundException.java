/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 * 
 */
public class OwnerNotFoundException extends RuntimeException {

	/**
	 * 
	 * @param ownerId identifiant du propriétaire
	 */
	public OwnerNotFoundException(Integer ownerId) {
        super("Owner not found with id " + ownerId); 
	}

}
