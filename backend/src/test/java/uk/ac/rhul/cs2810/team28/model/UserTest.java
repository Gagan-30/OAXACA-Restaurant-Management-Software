package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.user.User;

public class UserTest {

  // Test 1 - Testing to check if the roles and name for waiters are set properly.
  @Test
  void testToCheckConstructors() {
    User user = new User("Ameera", "WAITER");

    assertEquals("Ameera", user.getName());
    assertEquals("WAITER", user.getRole());


    assertNull(user.getId());
  }


  // Test 2 - This test checks if the values are correctly updates and return the updates values.
  @Test
  void testToUpdateCorrectValues() {
    User user = new User();

    user.setName("Rob");
    user.setRole("MANAGER");

    // Verify the values were stored properly
    assertEquals("Rob", user.getName());
    assertEquals("MANAGER", user.getRole());
  }


  // Test 3 - Validating the null values.
  @Test
  void allowsNullValues_whenNoValidationExists() {
    User user = new User();

    user.setName(null);
    user.setRole(null);

    // Model does not prevent null values
    assertNull(user.getName());
    assertNull(user.getRole());
  }

  // Test 4 - testing default constructor
  // creates empty waiter
  @Test
  void testDefaultConstructor() {
    User emptyUser = new User();
    assertNull(emptyUser.getName());
    assertNull(emptyUser.getRole());
    assertNull(emptyUser.getId());
  }

}
