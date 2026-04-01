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
  // Test 5 - Testing the 4-parameter constructor, username, and password
  @Test
  void testFourParameterConstructorAndCredentials() {
    User user = new User("John Doe", "WAITER", "johndoe123", "securePass!@#");

    assertEquals("John Doe", user.getName());
    assertEquals("WAITER", user.getRole());
    assertEquals("johndoe123", user.getUsername());
    assertEquals("securePass!@#", user.getPassword());
  }

  // Test 6 - Testing both branches of getSalesCount (null fallback vs explicit value)
  @Test
  void testSalesCount_BothTernaryBranches() {
    User user = new User();

    // Branch 1: Initialized to 0
    assertEquals(0, user.getSalesCount());

    // Branch 2: Explicitly set value
    user.setSalesCount(42);
    assertEquals(42, user.getSalesCount());

    // Branch 3: Force null to hit fallback
    org.springframework.test.util.ReflectionTestUtils.setField(user, "salesCount", null);
    assertEquals(0, user.getSalesCount());
  }

  @Test
  void testTotalRevenue_BothTernaryBranches() {
    User user = new User();

    // Branch 1: Initialized to 0.0
    assertEquals(0.0, user.getTotalRevenue());

    // Branch 2: Explicitly set value
    user.setTotalRevenue(150.75);
    assertEquals(150.75, user.getTotalRevenue());

    // Branch 3: Force null to hit fallback
    org.springframework.test.util.ReflectionTestUtils.setField(user, "totalRevenue", null);
    assertEquals(0.0, user.getTotalRevenue());
  }

  @Test
  void testTotalProfit_BothTernaryBranches() {
    User user = new User();

    // Branch 1: Initialized to 0.0
    assertEquals(0.0, user.getTotalProfit());

    // Branch 2: Explicitly set value
    user.setTotalProfit(75.50);
    assertEquals(75.50, user.getTotalProfit());

    // Branch 3: Force null to hit fallback
    org.springframework.test.util.ReflectionTestUtils.setField(user, "totalProfit", null);
    assertEquals(0.0, user.getTotalProfit());
  }

  @Test
  void testSettersAndGettersForUsernameAndPassword() {
    User user = new User();
    user.setUsername("testuser");
    user.setPassword("testpass");
    assertEquals("testuser", user.getUsername());
    assertEquals("testpass", user.getPassword());
  }
}
