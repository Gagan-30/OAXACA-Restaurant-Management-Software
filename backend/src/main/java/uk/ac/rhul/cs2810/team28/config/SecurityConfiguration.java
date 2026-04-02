package uk.ac.rhul.cs2810.team28.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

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
                  .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                     response.setStatus(401);
                     response.setContentType("application/json");
                     response.getWriter().write("{\"error\":\"Unauthorized\"}");
                  }))
            .authorizeHttpRequests(auth -> auth
            		
                    // H2 console
                    .requestMatchers("/h2-console/**").permitAll()
                    .requestMatchers("/api/repair/**").permitAll()
                    
                    // Swagger UI and OpenAPI JSON
                    .requestMatchers(
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/v3/api-docs.yaml",
                            "/swagger-ui.html"
                    ).permitAll()

                   // WebSocket/SockJS handshake endpoints
                   .requestMatchers("/ws", "/ws/**").permitAll()
                    
            // Auth endpoints
            .requestMatchers(HttpMethod.POST, "/api/auth/signup").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/auth/login").authenticated()
            .requestMatchers(HttpMethod.POST, "/api/auth/logout").permitAll()

                    // Allow anyone to view menu items
                    .requestMatchers(HttpMethod.GET, "/menuitems", "/menuitems/**").permitAll()
                    
                    // Allow anyone to create an order
                    .requestMatchers(HttpMethod.POST, "/api/orders").permitAll()

                    // Allow customers to view their own orders by table number
                    .requestMatchers(HttpMethod.GET, "/api/orders/customer").permitAll()

                    // Allow customers to fetch and request table bill/payment
                    .requestMatchers(HttpMethod.GET, "/api/orders/*/bill").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/*/request-payment").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/*/payment").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/*/payment/confirm").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/orders/{tableId}/bill").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/{tableId}/request-payment").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/{orderId}/payment").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/orders/{orderId}/payment/confirm").permitAll()

                    // Allow customers to retrieve public table lists safely
                    .requestMatchers(HttpMethod.GET, "/api/tables", "/api/tables/**").permitAll()

                    // Allow customers to bootstrap and validate a table session
                    .requestMatchers(HttpMethod.POST, "/api/tables/session").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/tables/session/validate").permitAll()
                    
                    // Allow customers to trigger basic notifications manually
                    .requestMatchers(HttpMethod.POST, "/api/notifications").permitAll()
                    
                 // Only users with WAITER or ADMIN role can access waiter endpoints
                    .requestMatchers("/api/orders/*/waiter/**").hasAnyRole("WAITER", "ADMIN", "MANAGER")
                    
                 // Only users with KITCHEN or ADMIN role can access kitchen endpoints
                    .requestMatchers("/api/orders/*/kitchen/**").hasAnyRole("KITCHEN", "ADMIN", "MANAGER")
                    
                 // Must be logged in to update or delete orders
                    .requestMatchers(HttpMethod.PUT, "/api/orders/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/api/orders/**").authenticated()
                    
                 // Must be logged in to modify menu items
                    .requestMatchers(HttpMethod.POST, "/menuitems", "/menuitems/**").authenticated()
                    .requestMatchers(HttpMethod.PUT, "/menuitems", "/menuitems/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/menuitems", "/menuitems/**").authenticated()

                     // Only user with ADMIN role can access admin management endpoints
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    
                    // Only users with MANAGER or ADMIN role can access manager endpoints
                    .requestMatchers("/api/manager/**").hasAnyRole("MANAGER", "ADMIN")
                    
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
  public UserDetailsService users(UserRepository userRepository) {
   return username -> userRepository.findByUsername(username)
      .map(user -> org.springframework.security.core.userdetails.User
         .withUsername(user.getUsername())
         .password(user.getPassword())
         .roles(user.getRole())
         .build())
      .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException(
         "User not found: " + username));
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