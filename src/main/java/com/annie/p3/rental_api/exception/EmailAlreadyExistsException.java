package com.annie.p3.rental_api.exception;

import jakarta.annotation.Nullable;

/**
 * Signale qu’un compte utilise déjà l’adresse email fournie lors de l’inscription.
 */
@SuppressWarnings("serial")
public class EmailAlreadyExistsException extends RuntimeException {

	/** Crée l’exception avec le message par défaut */
	public EmailAlreadyExistsException() {
	    this(null);
	}

	/**
	 * Crée l’exception avec un message personnalisé ou le message par défaut.
	 *
	 * @param message message personnalisé, ou {@code null} pour utiliser le message par défaut
	 */
	public EmailAlreadyExistsException(@Nullable String message) {
		 super(message == null ? "Email already exists" : message);
	}

}
