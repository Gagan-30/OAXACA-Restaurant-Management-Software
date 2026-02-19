package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class WaiterTest {

  // Test 1 - Testing to check if the roles and name for waiters are set properly.
  @Test
  void testToCheckConstructors() {
    Waiter waiter = new Waiter("Ameera", "WAITER");

    assertEquals("Ameera", waiter.getName());
    assertEquals("WAITER", waiter.getRole());


    assertNull(waiter.getId());
  }


  // Test 2 - This test checks if the values are correctly updates and return the updates values.
  @Test
  void testToUpdateCorrectValues() {
    Waiter waiter = new Waiter();

    waiter.setName("Rob");
    waiter.setRole("MANAGER");

    // Verify the values were stored properly
    assertEquals("Rob", waiter.getName());
    assertEquals("MANAGER", waiter.getRole());
  }


  // Test 3 - Validating the null values.
  @Test
  void allowsNullValues_whenNoValidationExists() {
    Waiter waiter = new Waiter();

    waiter.setName(null);
    waiter.setRole(null);

    // Model does not prevent null values
    assertNull(waiter.getName());
    assertNull(waiter.getRole());
  }

  // Test 4 - testing default constructor
  // creates empty waiter
  @Test
  void testDefaultConstructor() {
    Waiter emptyWaiter = new Waiter();
    assertNull(emptyWaiter.getName());
    assertNull(emptyWaiter.getRole());
    assertNull(emptyWaiter.getId());
  }

}
