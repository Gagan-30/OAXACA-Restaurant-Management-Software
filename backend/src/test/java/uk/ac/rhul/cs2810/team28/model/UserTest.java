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
  void testSalesCountBranches() {
    User user = new User();

    // Branch 1: What happens when it's initially created (usually defaults to 0)
    assertEquals(0, user.getSalesCount());

    // Branch 2: What happens when we explicitly set a value
    user.setSalesCount(15);
    assertEquals(15, user.getSalesCount());
  }

  @Test
  void testGetSalesCountBranches() {
    User user = new User();

    // Branch 1: Test the default/null state.
    // If your getter has a fallback (like returning 0 when null), this hits that branch.
    // If it doesn't have a fallback, change the expected value to null: assertNull(user.getSalesCount());
    assertEquals(0, user.getSalesCount());

    // Branch 2: Test the initialized state.
    // This hits the branch where the value actually exists.
    user.setSalesCount(42);
    assertEquals(42, user.getSalesCount());
  }

  @Test
  void testGetSalesCount_BothTernaryBranches() {
    User user = new User();

    // Branch 1 (False condition): salesCount is currently null.
    // This forces the ternary operator to execute the ": 0" side.
    assertEquals(0, user.getSalesCount());

    // Branch 2 (True condition): salesCount is now explicitly set.
    // This forces the ternary operator to execute the "? salesCount" side.
    user.setSalesCount(42);
    assertEquals(42, user.getSalesCount());
  }

  @Test
  void testGetSalesCount_ForceNullBranch() {
    User user = new User();

    // 1. Test the "True" branch (it's 0 by default)
    assertEquals(0, user.getSalesCount());

    // 2. Force the field to be null using Reflection to hit the "False" branch
    // This is the only way to hit the ": 0" side of your ternary operator
    org.springframework.test.util.ReflectionTestUtils.setField(user, "salesCount", null);

    // This call now executes the 'salesCount != null' is FALSE branch
    assertEquals(0, user.getSalesCount());

    // 3. Test with a normal value again
    user.setSalesCount(10);
    assertEquals(10, user.getSalesCount());
  }
}
