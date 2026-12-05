package fr.epsi.donjon_marchand.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Autorise le front Vue (autre origine) à appeler l'API avec ses cookies.
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Origine du front
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        // Méthodes autorisées, OPTIONS = preflight
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // En-têtes envoyés par le front : body JSON + jeton CSRF
        configuration.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));

        // Autorise l'envoi du cookie de session (JSESSIONID)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
         source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
