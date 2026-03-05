package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import uk.ac.rhul.cs2810.team28.model.Waiter;
import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

  private final WaiterRepository waiterRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthenticationController(WaiterRepository waiterRepository, PasswordEncoder passwordEncoder) {
    this.waiterRepository = waiterRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @PostMapping("/signup")
  public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
    if (request == null
        || request.username == null
        || request.password == null
        || request.fullName == null
        || request.role == null
        || request.username.trim().isEmpty()
        || request.password.trim().isEmpty()
        || request.fullName.trim().isEmpty()
        || request.role.trim().isEmpty()) {
      return ResponseEntity.badRequest().body("Invalid signup payload.");
    }

    String username = request.username.trim();
    if (waiterRepository.findByUsername(username).isPresent()) {
      return ResponseEntity.status(409).body("Username already exists.");
    }

    String normalizedRole = request.role.trim().toUpperCase();
    if (!normalizedRole.equals("WAITER") && !normalizedRole.equals("KITCHEN")) {
      return ResponseEntity.badRequest().body("Role must be WAITER or KITCHEN.");
    }

    Waiter user = new Waiter();
    user.setName(request.fullName.trim());
    user.setUsername(username);
    user.setPassword(passwordEncoder.encode(request.password));
    user.setRole(normalizedRole);

    Waiter saved = waiterRepository.save(user);
    return ResponseEntity.ok(new LoginResponse(saved.getId(), saved.getUsername(), saved.getRole(), saved.getName()));
  }

  // Login - once the Login in frontend is correct proceed to login
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(Authentication authentication) {
    String username = authentication.getName();

    var waiter = waiterRepository.findByUsername(username).orElse(null);
    Long staffId = (waiter != null) ? waiter.getId() : null;
    String role = (waiter != null) ? waiter.getRole() : extractRole(authentication);
    String name = (waiter != null) ? waiter.getName() : "Unknown";

    return ResponseEntity.ok(new LoginResponse(staffId, username, role, name));
  }

  // Me - returns info about the currently authenticated user
  @GetMapping("/me")
      public ResponseEntity<LoginResponse> me(Authentication authentication) {

        String username = authentication.getName();

    var waiter = waiterRepository.findByUsername(username).orElse(null);
    Long staffId = (waiter != null) ? waiter.getId() : null;
    String resolvedUsername = (waiter != null) ? waiter.getUsername() : username;
    String role = (waiter != null) ? waiter.getRole() : extractRole(authentication);
    String name = (waiter != null) ? waiter.getName() : "Unknown";

        return ResponseEntity.ok(
                new LoginResponse(
        staffId,
        resolvedUsername,
        role,
        name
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
    public String name;

    public LoginResponse(Long staffId, String username, String role, String name) {
      this.staffId = staffId;
      this.username = username;
      this.role = role;
      this.name = name;
    }
  }

  public static class SignupRequest {
    public String fullName;
    public String username;
    public String password;
    public String role;
  }
}