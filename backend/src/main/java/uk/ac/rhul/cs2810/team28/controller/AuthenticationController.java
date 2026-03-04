package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    String role = (waiter != null) ? waiter.getRole() : "UNKNOWN";

    return ResponseEntity.ok(new LoginResponse(staffId, username, role));
  }

  // Me - returns info about the currently authenticated user
  @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(Authentication authentication) {

        String username = authentication.getName();

        var waiter = waiterRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        return ResponseEntity.ok(
                new LoginResponse(
                        waiter.getId(),
                        waiter.getUsername(),
                        waiter.getRole()
                )
        );
    }

  // Logout for HTTP Basic is client-side (frontend clears stored credentials)
  @PostMapping("/logout")
  public ResponseEntity<Void> logout() {
    return ResponseEntity.noContent().build();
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