package uk.ac.rhul.cs2810.team28.controller.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private AdminUserController adminUserController;

  private User testUser;

  @BeforeEach
  void setUp() {
    testUser = new User();
    // Assuming your User entity has an setId method or reflection is used.
    // If not, the mock repository will just return this user instance.
    testUser.setName("TestUser");
    testUser.setUsername("test_user");
    testUser.setRole("WAITER");
    testUser.setSalesCount(7);
    testUser.setPassword("oldPassword");
  }

  // ==========================================
  // GET ALL USERS TESTS
  // ==========================================

  @Test
  void getAllUsers_returnsUserDataIncludingSalesCount() {
    when(userRepository.findAll()).thenReturn(List.of(testUser));

    ResponseEntity<List<AdminUserController.UserDTO>> response = adminUserController.getAllUsers();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    List<AdminUserController.UserDTO> body = response.getBody();
    assertNotNull(body);
    assertEquals(1, body.size());
    assertEquals("TestUser", body.get(0).name);
    assertEquals("test_user", body.get(0).username);
    assertEquals("WAITER", body.get(0).role);
    assertEquals(7, body.get(0).salesCount);
  }

  // ==========================================
  // DELETE USER TESTS
  // ==========================================

  @Test
  void deleteUser_Exists_ReturnsNoContent() {
    when(userRepository.existsById(1L)).thenReturn(true);

    ResponseEntity<Void> response = adminUserController.deleteUser(1L);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(userRepository).deleteById(1L);
  }

  @Test
  void deleteUser_NotFound_ReturnsNotFound() {
    when(userRepository.existsById(99L)).thenReturn(false);

    ResponseEntity<Void> response = adminUserController.deleteUser(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    verify(userRepository, never()).deleteById(anyLong());
  }

  // ==========================================
  // UPDATE PASSWORD TESTS
  // ==========================================

  @Test
  void updatePassword_NullRequest_ReturnsBadRequest() {
    ResponseEntity<String> response = adminUserController.updatePassword(1L, null);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Password cannot be empty.", response.getBody());
  }

  @Test
  void updatePassword_NullPassword_ReturnsBadRequest() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = null;

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  void updatePassword_EmptyPassword_ReturnsBadRequest() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "   "; // Tests the .trim().isEmpty() branch

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  void updatePassword_UserNotFound_ReturnsNotFound() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "newSecurePassword";

    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseEntity<String> response = adminUserController.updatePassword(99L, request);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void updatePassword_Success_ReturnsOkAndSavesUser() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "newSecurePassword";

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(passwordEncoder.encode("newSecurePassword")).thenReturn("encodedPassword");

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("Password updated successfully.", response.getBody());
    assertEquals("encodedPassword", testUser.getPassword());
    verify(userRepository).save(testUser);
  }

  // ==========================================
  // NESTED CLASS / DTO TESTS
  // ==========================================

  @Test
  void testPasswordUpdateRequest_PublicFieldAccess() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "securePassword123";

    assertEquals("securePassword123", request.newPassword);
  }

  @Test
  void testUserDTO_ConstructorAndPublicFields() {
    // Tests the DTO explicitly to ensure the constructor maps fields correctly
    AdminUserController.UserDTO dto = new AdminUserController.UserDTO(5L, "Admin", "admin_user", "MANAGER", 10);

    assertEquals(5L, dto.id);
    assertEquals("Admin", dto.name);
    assertEquals("admin_user", dto.username);
    assertEquals("MANAGER", dto.role);
    assertEquals(10, dto.salesCount);
  }
}