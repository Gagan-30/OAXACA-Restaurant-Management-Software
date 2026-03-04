package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

  private final WaiterRepository waiterRepository;

  public AuthenticationController(WaiterRepository waiterRepository) {
    this.waiterRepository = waiterRepository;
  }

  // Login - once the Login in frontend is correct proceed to login
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(Authentication authentication) {
    String username = authentication.getName();

    var waiter = waiterRepository.findByUsername(username).orElse(null);
    Long staffId = (waiter != null) ? waiter.getId() : null;
    String role = (waiter != null) ? waiter.getRole() : extractRole(authentication);

    return ResponseEntity.ok(new LoginResponse(staffId, username, role));
  }

  // Me - returns info about the currently authenticated user
  @GetMapping("/me")
      public ResponseEntity<LoginResponse> me(Authentication authentication) {

        String username = authentication.getName();

    var waiter = waiterRepository.findByUsername(username).orElse(null);
    Long staffId = (waiter != null) ? waiter.getId() : null;
    String resolvedUsername = (waiter != null) ? waiter.getUsername() : username;
    String role = (waiter != null) ? waiter.getRole() : extractRole(authentication);

        return ResponseEntity.ok(
                new LoginResponse(
        staffId,
        resolvedUsername,
        role
                )
        );
    }

  // Logout for HTTP Basic is client-side (frontend clears stored credentials)
  @PostMapping("/logout")
  public ResponseEntity<Void> logout() {
    return ResponseEntity.noContent().build();
  }

  private String extractRole(Authentication authentication) {
    if (authentication == null || authentication.getAuthorities() == null) {
      return "UNKNOWN";
    }

    for (GrantedAuthority authority : authentication.getAuthorities()) {
      String auth = authority.getAuthority();
      if (auth != null && auth.startsWith("ROLE_")) {
        return auth.substring("ROLE_".length());
      }
    }

    return "UNKNOWN";
  }

  // Simple response DTO
  public static class LoginResponse {
    public Long staffId;
    public String username;
    public String role;

    public LoginResponse(Long staffId, String username, String role) {
      this.staffId = staffId;
      this.username = username;
      this.role = role;
    }
  }
}