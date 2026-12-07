package com.annie.p3.rental_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

import com.annie.p3.rental_api.service.JwtService;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

/** Configure l’accès à l’API par jeton Bearer, sans session HTTP. */
@Configuration
@EnableWebSecurity
public class ApiSecurityConfig {

    /** Initialise la configuration de la sécurité HTTP. */
    public ApiSecurityConfig() {
    }

    /**
     * Autorise l’inscription, la connexion et la lecture de la documentation sans
     * jeton.
     * Les routes métier protégées exigent un jeton Bearer valide.
     *
     * @param http       configuration de la sécurité HTTP
     * @param jwtService service de vérification des jetons
     * @return chaîne de filtres de sécurité de l’API
     * @throws Exception si la construction de la chaîne échoue
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint((request, response, exception) -> {
                    response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                }))
                .authorizeHttpRequests(authorize -> authorize
                        // Laisse Spring traiter les erreurs et renvoyer le statut d’origine.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        // Swagger UI charge ses ressources et la description OpenAPI sans jeton.
                        .requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()
                        // Le navigateur charge les images via <img>, sans en-tête Authorization.
                        .requestMatchers(HttpMethod.GET, "/api/rentals/pictures/*").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), AnonymousAuthenticationFilter.class);

        return http.build();
    }

    /** Fournit l’encodeur BCrypt pour les mots de passe. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
