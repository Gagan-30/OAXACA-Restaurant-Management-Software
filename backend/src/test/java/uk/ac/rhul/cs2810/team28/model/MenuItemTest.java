package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Unit tests to check functionality of MenuItem class methods.
 */
public class MenuItemTest {
	
	@Test
	// Test 1 - Checks if constructor correctly sets all basic fields
	  void constructor_setsFieldsCorrectly() {
	    MenuItem item = new MenuItem("Soup", "Hot soup", 4.50, MenuCategory.STARTER);

	    assertEquals("Soup", item.getName());
	    assertEquals("Hot soup", item.getDescription());
	    assertEquals(4.50, item.getPrice(), 0.0001);
	    assertEquals(MenuCategory.STARTER, item.getCategory());
	  }
	
	@Test
	// Test 2 - Checks that default constructor sets available to true
	  void defaultConstructor_availableDefaultsToTrue() {
	    MenuItem item = new MenuItem();
	    assertTrue(item.isAvailable());
	  }
	
	 @Test
	// Test 3 - Checks that item is NOT in stock when available is false
	  void isInStock_falseWhenAvailableIsFalse_evenIfQuantityPositive() {
	    MenuItem item = new MenuItem();
	    item.setAvailable(false);
	    item.setQuantity(10);

	    assertFalse(item.isInStock());
	  }
	 
	 @Test
	// Test 4 - Checks that item is in stock when available is true and quantity > 0
	  void isInStock_trueWhenAvailableTrueAndQuantityGreaterThanZero() {
	    MenuItem item = new MenuItem();
	    item.setAvailable(true);
	    item.setQuantity(3);

	    assertTrue(item.isInStock());
	  }
	 
	 @Test
	// Test 5 - Checks that item is NOT in stock when quantity is zero
	  void isInStock_falseWhenAvailableTrueButQuantityIsZero() {
	    MenuItem item = new MenuItem();
	    item.setAvailable(true);
	    item.setQuantity(0);

	    assertFalse(item.isInStock());
	  }
	 
	 @Test
	// Test 6 - Checks that ingredients string is correctly split and trimmed into a list
	  void getIngredientsList_splitsAndTrimsIngredients() {
	    MenuItem item = new MenuItem();
	    item.setIngredients("milk, eggs ,  flour  ");

	    List<String> expected = Arrays.asList("milk", "eggs", "flour");
	    assertEquals(expected, item.getIngredientsList());
	  }

	 @Test
	// Test 7 - Checks that allergies string is correctly split and trimmed into a list
	  void getAllergiesList_splitsAndTrimsAllergies() {
	    MenuItem item = new MenuItem();
	    item.setAllergies("nuts,  gluten , dairy");

	    List<String> expected = Arrays.asList("nuts", "gluten", "dairy");
	    assertEquals(expected, item.getAllergiesList());
	  }
}
