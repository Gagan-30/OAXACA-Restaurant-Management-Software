package uk.ac.rhul.cs2810.team28.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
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
            .httpBasic(withDefaults())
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
                    
            // Auth endpoints (require valid login via Basic Auth)
            .requestMatchers(HttpMethod.POST, "/api/auth/login").authenticated()
            .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()

                    // Allow anyone to view menu items
                    .requestMatchers(HttpMethod.GET, "/menuitems/**").permitAll()
                    
                    // Allow anyone to create an order
                    .requestMatchers(HttpMethod.POST, "/api/orders").permitAll()
                    
                 // Only users with WAITER or ADMIN role can access waiter endpoints
                    .requestMatchers("/api/orders/*/waiter/**").hasAnyRole("WAITER", "ADMIN")
                    
                 // Only users with KITCHEN or ADMIN role can access kitchen endpoints
                    .requestMatchers("/api/orders/*/kitchen/**").hasAnyRole("KITCHEN", "ADMIN")
                    
                 // Must be logged in to update or delete orders
                    .requestMatchers(HttpMethod.PUT, "/api/orders/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/api/orders/**").authenticated()
                    
                 // Must be logged in to modify menu items
                    .requestMatchers(HttpMethod.POST, "/menuitems/**").authenticated()
                    .requestMatchers(HttpMethod.PUT, "/menuitems/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/menuitems/**").authenticated()
                    
                 // Any other request requires login
                    .anyRequest().authenticated()

            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())); // for H2 console frames

    return http.build();
  }

  /**
   * Creates test users stored in memory with encoded passwords and roles.
   *
   * @param encoder used to securely encode user passwords
   * @return a UserDetailsService containing predefined users
   */
  @Bean
  public UserDetailsService users(PasswordEncoder encoder) {

    UserDetails waiter = User.builder() // Waiter user
        .username("waiter")
        .password(encoder.encode("password"))
        .roles("WAITER")
        .build();

    UserDetails kitchen = User.builder() // Kitchen user
        .username("kitchen")
        .password(encoder.encode("password"))
        .roles("KITCHEN")
        .build();

   UserDetails admin = User.builder() // Admin user
      .username("admin")
      .password(encoder.encode("password"))
      .roles("ADMIN")
      .build();

   return new InMemoryUserDetailsManager(waiter, kitchen, admin);
  }
  
  /**
   * Creates a password encoder that uses BCrypt to securely hash passwords.
   *
   * @return a PasswordEncoder for encrypting passwords
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
	  return new BCryptPasswordEncoder();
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