package com.annie.p3.rental_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d’entrée de l’API REST d'annonces de location.
 */
@SpringBootApplication
public class RentalApiApplication {

	/** Initialise la classe de configuration de l’application. */
	public RentalApiApplication() {
	}

	/**
	 * Démarre l’application Spring Boot.
	 * 
	 * @param args arguments de la ligne de commande
	 */
	public static void main(String[] args) {
		SpringApplication.run(RentalApiApplication.class, args);
	}

}
