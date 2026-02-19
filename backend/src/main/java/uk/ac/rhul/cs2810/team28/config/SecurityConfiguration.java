package uk.ac.rhul.cs2810.team28.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configures security settings.
 */
@Configuration
public class SecurityConfiguration {
  /**
   * Configures the HTTP security filter chain.
   *
   * @param http the HTTP security
   * @return the configured security
   * @throws Exception if configuration fail
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable()).cors(withDefaults())
            .authorizeHttpRequests(auth -> auth
                    // H2 console
                    .requestMatchers("/h2-console/**").permitAll()
                    // Swagger UI and OpenAPI JSON
                    .requestMatchers(
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/v3/api-docs.yaml",
                            "/swagger-ui.html"
                    ).permitAll()
                    // Allow all API endpoints for dev/testing
                    .requestMatchers("/**").permitAll()
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())); // for H2 console frames

    return http.build();
  }

  /**
   * Defines CORS.
   *
   * @return configured CORS
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(Arrays.asList("http://localhost:5173")); // must be exact origin
    config.setAllowedHeaders(Arrays.asList("*"));
    config.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
    config.setAllowCredentials(true); // <--- must be true if frontend uses cookies
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}

