package uk.ac.rhul.cs2810.team28.controller.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for admin user operations.
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository UserRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for AdminUserController.
     * 
     * @param UserRepository  The user repository.
     * @param passwordEncoder The password encoder.
     */
    public AdminUserController(UserRepository UserRepository, PasswordEncoder passwordEncoder) {
        this.UserRepository = UserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * GET /users
     * Gets all users.
     * 
     * @return A list of all users.
     */
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = new ArrayList<>();

        for (User user : UserRepository.findAll()) {
            users.add(new UserDTO(user.getId(), user.getName(), user.getUsername(), user.getRole(),
                    user.getSalesCount()));
        }

        return ResponseEntity.ok(users);
    }

    /**
     * DELETE users/{id}
     * Deletes a user.
     * 
     * @param id The ID of the user to delete.
     * @return A response entity.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!UserRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        UserRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PUT /users/{id}/password
     * Updates a user's password.
     * 
     * @param id      The ID of the user to update.
     * @param request The password update request.
     * @return A response entity.
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<String> updatePassword(@PathVariable Long id, @RequestBody PasswordUpdateRequest request) {
        if (request == null || request.newPassword == null || request.newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Password cannot be empty.");
        }

        return UserRepository.findById(id).map(user -> {
            // 1. Check against current password
            if (passwordEncoder.matches(request.newPassword, user.getPassword())) {
                return ResponseEntity.badRequest().body("New password cannot be the same as the current password.");
            }

            // 2. Check against password history
            for (String historicalHash : user.getPasswordHistory()) {
                if (passwordEncoder.matches(request.newPassword, historicalHash)) {
                    return ResponseEntity.badRequest().body("Cannot reuse a recently used password.");
                }
            }

            // 3. Add the *outgoing* password to the history list before overwriting it
            user.getPasswordHistory().add(user.getPassword());

            // 4. Limit history to the last 3 passwords (optional, but good practice)
            if (user.getPasswordHistory().size() > 3) {
                user.getPasswordHistory().remove(0); // removes the oldest one
            }

            // 5. Save the new password
            user.setPassword(passwordEncoder.encode(request.newPassword));
            UserRepository.save(user);
            return ResponseEntity.ok("Password updated successfully.");
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT users/{id}/role
     * Updates a user's role.
     * 
     * @param id      The ID of the user to update.
     * @param request The role update request.
     * @return A response entity.
     */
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

    /**
     * PUT users//{id}/details
     * Updates a user's details.
     * 
     * @param id      The ID of the user to update.
     * @param request The user details update request.
     * @return A response entity.
     */
    @PutMapping("/{id}/details")
    public ResponseEntity<String> updateUserDetails(@PathVariable Long id,
            @RequestBody UserDetailsUpdateRequest request) {
        if (request == null || request.username == null || request.username.trim().isEmpty() || request.name == null
                || request.name.trim().isEmpty()) {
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

    /**
     * Data transfer object for role update requests.
     */
    public static class RoleUpdateRequest {
        public String newRole;
    }

    /**
     * Data transfer object for user details update requests.
     */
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

    /**
     * Data transfer object for password update requests.
     */
    public static class PasswordUpdateRequest {
        public String newPassword;
    }

    /**
     * Data transfer object for user details update requests.
     */
    public static class UserDetailsUpdateRequest {
        public String username;
        public String name;
    }
}