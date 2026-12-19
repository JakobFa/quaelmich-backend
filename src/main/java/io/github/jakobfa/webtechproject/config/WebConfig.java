package io.github.jakobfa.webtechproject.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Zentrale CORS-Konfiguration für alle Routen (statt @CrossOrigin an jedem Controller).
 * Die erlaubten Frontend-Adressen stehen in application.properties.
 *
 * Die Regeln gelten als Bean für den Zugriffsschutz (SecurityConfig, .cors()): So tragen auch dessen eigene
 * Antworten die CORS-Header, vor allem 401 bei abgelaufenem Login. Ohne sie sieht der Browser nur "keine
 * Antwort", und das Frontend kann nicht zur Anmeldung schicken.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final String[] allowedOrigins;
	private final UserDecisionInterceptor userDecisions;

	public WebConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins,
			UserDecisionInterceptor userDecisions) {
		this.allowedOrigins = allowedOrigins;
		this.userDecisions = userDecisions;
	}

	/** Änderungen des Nutzers am Plan nehmen den Einheiten das KI-Zeichen */
	@Override
	public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
		registry.addInterceptor(userDecisions).addPathPatterns("/**").excludePathPatterns("/mcp", "/oauth/**", "/auth/**", "/internal/**");
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(List.of(allowedOrigins));
		cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
		cors.addAllowedHeader(CorsConfiguration.ALL);
		// damit das Frontend beim .fit-Download den Dateinamen lesen darf
		cors.addExposedHeader("Content-Disposition");
		cors.setMaxAge(1800L);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", cors);
		return source;
	}

}
