package com.annie.p3.rental_api.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Déclare les informations de l’API et le mode d’authentification affichés dans
 * Swagger UI.
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "Chatop · Rental API", description = "API de gestion des annonces de location."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    /** Initialise la configuration OpenAPI. */
    public OpenApiConfig() {
    }
}
