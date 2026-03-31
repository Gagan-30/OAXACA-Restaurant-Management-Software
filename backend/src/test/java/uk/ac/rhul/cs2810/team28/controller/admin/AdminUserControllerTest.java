package uk.ac.rhul.cs2810.team28.controller.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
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
import org.springframework.test.util.ReflectionTestUtils;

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
    ReflectionTestUtils.setField(testUser, "id", 1L);
    testUser.setName("TestUser");
    testUser.setUsername("test_user");
    testUser.setRole("WAITER");
    testUser.setSalesCount(7);
    testUser.setPassword("oldPassword");

    // Ensure the password history list is initialized for the tests
    if (testUser.getPasswordHistory() == null) {
      testUser.setPasswordHistory(new ArrayList<>());
    }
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
  void updatePassword_NullRequestOrFields_ReturnsBadRequest() {
    // 1. Request is Null
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updatePassword(1L, null).getStatusCode());

    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();

    // 2. Field is Null
    request.newPassword = null;
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updatePassword(1L, request).getStatusCode());

    // 3. Field is Empty
    request.newPassword = "   ";
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updatePassword(1L, request).getStatusCode());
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
  void updatePassword_SameAsOldPassword_ReturnsBadRequest() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "oldPassword";

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    // Mock the encoder to return true when comparing the raw input with the stored hash
    when(passwordEncoder.matches("oldPassword", "oldPassword")).thenReturn(true);

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("New password cannot be the same as the current password.", response.getBody());

    // Verify we did NOT save the user
    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void updatePassword_MatchesHistoricalPassword_ReturnsBadRequest() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "historicalPassword";

    // Add a fake historical hash to the user
    testUser.getPasswordHistory().add("historicalHash123");

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    // Mock encoder: It doesn't match the current password...
    when(passwordEncoder.matches("historicalPassword", "oldPassword")).thenReturn(false);
    // ...but it DOES match the historical password!
    when(passwordEncoder.matches("historicalPassword", "historicalHash123")).thenReturn(true);

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Cannot reuse a recently used password.", response.getBody());
    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void updatePassword_HistoryLimitExceeded_RemovesOldestAndSaves() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "brandNewPassword";

    // Fill the history to the maximum allowed size before updating
    testUser.getPasswordHistory().add("hash1");
    testUser.getPasswordHistory().add("hash2");
    testUser.getPasswordHistory().add("hash3");

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    // Ensure it doesn't match any existing hashes
    when(passwordEncoder.matches(eq("brandNewPassword"), anyString())).thenReturn(false);
    when(passwordEncoder.encode("brandNewPassword")).thenReturn("encodedBrandNewPassword");

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());

    // Verify that the history size is 3, "hash1" was removed, and "oldPassword" was added
    assertEquals(3, testUser.getPasswordHistory().size());
    assertFalse(testUser.getPasswordHistory().contains("hash1"));
    assertTrue(testUser.getPasswordHistory().contains("oldPassword"));

    assertEquals("encodedBrandNewPassword", testUser.getPassword());
    verify(userRepository).save(testUser);
  }

  @Test
  void updatePassword_Success_ReturnsOkAndSavesUser() {
    AdminUserController.PasswordUpdateRequest request = new AdminUserController.PasswordUpdateRequest();
    request.newPassword = "newSecurePassword";

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    // Mock the encoder logic to return false for all duplication checks
    when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
    when(passwordEncoder.encode("newSecurePassword")).thenReturn("encodedPassword");

    ResponseEntity<String> response = adminUserController.updatePassword(1L, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("Password updated successfully.", response.getBody());
    assertEquals("encodedPassword", testUser.getPassword());

    // Verify the old password was added to the history
    assertTrue(testUser.getPasswordHistory().contains("oldPassword"));

    verify(userRepository).save(testUser);
  }

  // ==========================================
  // UPDATE ROLE TESTS
  // ==========================================

  @Test
  void updateRole_NullRequestOrFields_ReturnsBadRequest() {
    // 1. Request is Null
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateRole(1L, null).getStatusCode());

    AdminUserController.RoleUpdateRequest request = new AdminUserController.RoleUpdateRequest();

    // 2. Field is Null
    request.newRole = null;
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateRole(1L, request).getStatusCode());

    // 3. Field is Empty
    request.newRole = "   ";
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateRole(1L, request).getStatusCode());
  }

  @Test
  void updateRole_UserNotFound_ReturnsNotFound() {
    AdminUserController.RoleUpdateRequest request = new AdminUserController.RoleUpdateRequest();
    request.newRole = "MANAGER";

    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseEntity<String> response = adminUserController.updateRole(99L, request);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void updateRole_Success_UpperCasesAndSaves() {
    AdminUserController.RoleUpdateRequest request = new AdminUserController.RoleUpdateRequest();
    request.newRole = "manager"; // Test lowercase gets upper-cased

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

    ResponseEntity<String> response = adminUserController.updateRole(1L, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("MANAGER", testUser.getRole()); // Should be upper-cased
    verify(userRepository).save(testUser);
  }

  // ==========================================
  // UPDATE USER DETAILS TESTS
  // ==========================================

  @Test
  void updateUserDetails_NullRequestOrFields_ReturnsBadRequest() {
    // 1. Request is Null
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateUserDetails(1L, null).getStatusCode());

    AdminUserController.UserDetailsUpdateRequest request = new AdminUserController.UserDetailsUpdateRequest();

    // 2. Username is Null
    request.username = null;
    request.name = "Valid Name";
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateUserDetails(1L, request).getStatusCode());

    // 3. Username is Empty
    request.username = "  ";
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateUserDetails(1L, request).getStatusCode());

    // 4. Name is Null
    request.username = "valid_user";
    request.name = null;
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateUserDetails(1L, request).getStatusCode());

    // 5. Name is Empty
    request.name = "   ";
    assertEquals(HttpStatus.BAD_REQUEST, adminUserController.updateUserDetails(1L, request).getStatusCode());
  }

  @Test
  void updateUserDetails_UserNotFound_ReturnsNotFound() {
    AdminUserController.UserDetailsUpdateRequest request = new AdminUserController.UserDetailsUpdateRequest();
    request.username = "new_username";
    request.name = "New Name";

    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseEntity<String> response = adminUserController.updateUserDetails(99L, request);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void updateUserDetails_UsernameAlreadyExistsOnDifferentUser_ReturnsBadRequest() {
    AdminUserController.UserDetailsUpdateRequest request = new AdminUserController.UserDetailsUpdateRequest();
    request.username = "existing_username";
    request.name = "New Name";

    User otherUser = new User();
    ReflectionTestUtils.setField(otherUser, "id", 2L); // Different ID from testUser (1L)

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(userRepository.findByUsername("existing_username")).thenReturn(Optional.of(otherUser));

    ResponseEntity<String> response = adminUserController.updateUserDetails(1L, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Username already exists.", response.getBody());
  }

  @Test
  void updateUserDetails_Success_SameUsernameOrUnique_ReturnsOk() {
    AdminUserController.UserDetailsUpdateRequest request = new AdminUserController.UserDetailsUpdateRequest();
    request.username = "test_user"; // Same username as before
    request.name = "Updated Name";

    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(userRepository.findByUsername("test_user")).thenReturn(Optional.of(testUser)); // Exists, but is same user

    ResponseEntity<String> response = adminUserController.updateUserDetails(1L, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("test_user", testUser.getUsername());
    assertEquals("Updated Name", testUser.getName());
    verify(userRepository).save(testUser);
  }

  // ==========================================
  // NESTED CLASS / DTO TESTS
  // ==========================================

  @Test
  void testDTOs_PublicFieldAccess() {
    AdminUserController.PasswordUpdateRequest pReq = new AdminUserController.PasswordUpdateRequest();
    pReq.newPassword = "pass";
    assertEquals("pass", pReq.newPassword);

    AdminUserController.RoleUpdateRequest rReq = new AdminUserController.RoleUpdateRequest();
    rReq.newRole = "ADMIN";
    assertEquals("ADMIN", rReq.newRole);

    AdminUserController.UserDetailsUpdateRequest udReq = new AdminUserController.UserDetailsUpdateRequest();
    udReq.name = "Name";
    udReq.username = "user";
    assertEquals("Name", udReq.name);
    assertEquals("user", udReq.username);

    AdminUserController.UserDTO dto = new AdminUserController.UserDTO(5L, "Admin", "admin_user", "MANAGER", 10);
    assertEquals(5L, dto.id);
    assertEquals("Admin", dto.name);
    assertEquals("admin_user", dto.username);
    assertEquals("MANAGER", dto.role);
    assertEquals(10, dto.salesCount);
  }
}