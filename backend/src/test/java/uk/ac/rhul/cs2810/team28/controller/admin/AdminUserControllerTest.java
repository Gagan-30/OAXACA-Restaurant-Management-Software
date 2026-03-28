package uk.ac.rhul.cs2810.team28.controller.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

/**
 * Basic unit tests for AdminUserController.
 */
class AdminUserControllerTest {

  private UserRepository userRepository;
  private PasswordEncoder passwordEncoder;
  private AdminUserController adminUserController;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    passwordEncoder = mock(PasswordEncoder.class);
    adminUserController = new AdminUserController(userRepository, passwordEncoder);
  }

  /**
   * Tests that getAllUsers returns sales count in the DTO.
   */
  @Test
  void getAllUsers_returnsUserDataIncludingSalesCount() {
    User user = new User();
    user.setName("TestUser");
    user.setUsername("test_user");
    user.setRole("WAITER");
    user.setSalesCount(7);

    when(userRepository.findAll()).thenReturn(List.of(user));

    ResponseEntity<List<AdminUserController.UserDTO>> response = adminUserController.getAllUsers();

    assertEquals(200, response.getStatusCode().value());
    List<AdminUserController.UserDTO> body = response.getBody();
    assert body != null;
    assertEquals(1, body.size());
    assertEquals("TestUser", body.get(0).name);
    assertEquals("test_user", body.get(0).username);
    assertEquals("WAITER", body.get(0).role);
    assertEquals(7, body.get(0).salesCount);
  }
}