package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.Waiter;
import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final WaiterRepository waiterRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(WaiterRepository waiterRepository, PasswordEncoder passwordEncoder) {
        this.waiterRepository = waiterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = new ArrayList<>();

        for (Waiter user : waiterRepository.findAll()) {
            users.add(new UserDTO(user.getId(), user.getName(), user.getUsername(), user.getRole()));
        }

        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!waiterRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        waiterRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<String> updatePassword(@PathVariable Long id, @RequestBody PasswordUpdateRequest request) {
        if (request == null || request.newPassword == null || request.newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Password cannot be empty.");
        }

        return waiterRepository.findById(id).map(user -> {
            user.setPassword(passwordEncoder.encode(request.newPassword));
            waiterRepository.save(user);
            return ResponseEntity.ok("Password updated successfully.");
        }).orElse(ResponseEntity.notFound().build());
    }

    public static class UserDTO {
        public Long id;
        public String name;
        public String username;
        public String role;

        public UserDTO(Long id, String name, String username, String role) {
            this.id = id;
            this.name = name;
            this.username = username;
            this.role = role;
        }
    }

    public static class PasswordUpdateRequest {
        public String newPassword;
    }
}