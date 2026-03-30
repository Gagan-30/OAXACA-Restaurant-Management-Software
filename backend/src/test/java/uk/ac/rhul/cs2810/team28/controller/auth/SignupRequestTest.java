package uk.ac.rhul.cs2810.team28.controller.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class SignupRequestTest {

  @Test
  void testFieldAssignment() {
    AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();
    request.fullName = "Alice Smith";
    request.username = "alicesmith";
    request.password = "password123";
    request.role = "WAITER";

    assertEquals("Alice Smith", request.fullName);
    assertEquals("alicesmith", request.username);
    assertEquals("password123", request.password);
    assertEquals("WAITER", request.role);
  }

  @Test
  void testDefaultFieldsAreNull() {
    // When created without setting fields
    AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();

    // Assert that all fields are null by default
    assertNull(request.fullName);
    assertNull(request.username);
    assertNull(request.password);
    assertNull(request.role);
  }

  @Test
  void testFieldModification() {
    // Create a request and then modify fields
    AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();
    request.fullName = "Bob Jones";
    request.username = "bobjones";
    request.password = "securePass";
    request.role = "KITCHEN";

    // Modify fields
    request.fullName = "Robert Jones";
    request.role = "MANAGER";

    // Assert changes
    assertEquals("Robert Jones", request.fullName);
    assertEquals("bobjones", request.username);
    assertEquals("securePass", request.password);
    assertEquals("MANAGER", request.role);
  }

  @Test
  void testKitchenRoleAssignment() {
    AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();
    request.role = "KITCHEN";
    assertEquals("KITCHEN", request.role);
  }

  @Test
  void testManagerRoleAssignment() {
    AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();
    request.role = "MANAGER";
    assertEquals("MANAGER", request.role);
  }


}
