package uk.ac.rhul.cs2810.team28.controller.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository UserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository UserRepository, PasswordEncoder passwordEncoder) {
        this.UserRepository = UserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = new ArrayList<>();

        for (User user : UserRepository.findAll()) {
            users.add(new UserDTO(user.getId(), user.getName(), user.getUsername(), user.getRole(), user.getSalesCount()));
        }

        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!UserRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        UserRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<String> updatePassword(@PathVariable Long id, @RequestBody PasswordUpdateRequest request) {
        if (request == null || request.newPassword == null || request.newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Password cannot be empty.");
        }

        return UserRepository.findById(id).map(user -> {
            user.setPassword(passwordEncoder.encode(request.newPassword));
            UserRepository.save(user);
            return ResponseEntity.ok("Password updated successfully.");
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<String> updateRole(@PathVariable Long id, @RequestBody RoleUpdateRequest request) {
        if (request == null || request.newRole == null || request.newRole.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Role cannot be empty.");
        }

        return UserRepository.findById(id).map(user -> {
            user.setRole(request.newRole.toUpperCase());
            UserRepository.save(user);
            return ResponseEntity.ok("Role updated successfully.");
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/details")
    public ResponseEntity<String> updateUserDetails(@PathVariable Long id, @RequestBody UserDetailsUpdateRequest request) {
        if (request == null || request.username == null || request.username.trim().isEmpty() || request.name == null || request.name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username and name cannot be empty.");
        }

        return UserRepository.findById(id).map(user -> {
            java.util.Optional<User> existing = UserRepository.findByUsername(request.username);
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                return ResponseEntity.badRequest().body("Username already exists.");
            }

            user.setUsername(request.username);
            user.setName(request.name);
            UserRepository.save(user);
            return ResponseEntity.ok("User details updated successfully.");
        }).orElse(ResponseEntity.notFound().build());
    }

    public static class RoleUpdateRequest {
        public String newRole;
    }

    public static class UserDTO {
        public Long id;
        public String name;
        public String username;
        public String role;
        public int salesCount;

        public UserDTO(Long id, String name, String username, String role, int salesCount) {
            this.id = id;
            this.name = name;
            this.username = username;
            this.role = role;
            this.salesCount = salesCount;
        }
    }

    public static class PasswordUpdateRequest {
        public String newPassword;
    }

    public static class UserDetailsUpdateRequest {
        public String username;
        public String name;
    }
}