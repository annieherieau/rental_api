/**
 * 
 */
package com.annie.p3.rental_api.exception;

/**
 *  Signale que une erreur lors une inscription ou d'une authentification
 */
@SuppressWarnings("serial")
public class AuthException extends RuntimeException {
	
	/**
	 * Crée une exception avec le motif de l'échec.
	 * 
	 * @param message
	 */
	public AuthException(String message) {
		super(message);
	}

}
