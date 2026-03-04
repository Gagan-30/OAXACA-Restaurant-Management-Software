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
	    item.setAllergies("Nuts,  Gluten , Dairy");

        List<String> expected = Arrays.asList("Nuts", "Gluten", "Dairy");
	    assertEquals(expected, item.getAllergiesList());
	  }

      @Test
      // Test 8 - checks that getIngredientsList returns an empty list when ingredients is null
      void getIngredientsList_returnsEmptyWhenNull() {
        MenuItem item = new MenuItem();
        item.setIngredients(null);

        assertTrue(item.getIngredientsList().isEmpty());
      }

      @Test
      // Test 9 - checks that getIngredientsList returns an empty list when ingredients is empty
      void getIngredientsList_returnEmptyWhenEmpty() {
        MenuItem item = new MenuItem();
        item.setIngredients("");

        assertTrue(item.getIngredientsList().isEmpty());
      }

      @Test
      // Test 9 - checks isInStock when quantity is null
      // should return true
      void isInStock_whenQuantityNull() {
        MenuItem item = new MenuItem();
        item.setAvailable(true);
        item.setQuantity(null);

        assertTrue(item.isInStock());
      }

      @Test
      // Test 10 - checks isINSyock when avilabliliy is false and quantity null
      // Should return false
      void isInStock_whenAvailabilityNull() {
        MenuItem item = new MenuItem();
        item.setAvailable(false);
        item.setQuantity(null);

        assertFalse(item.isInStock());
      }

      @Test
      // Test 11 - checks setIngredientsFromList can handle null list values
      void setIngredientsFromList_Null() {
        MenuItem item = new MenuItem();
        item.setIngredients("original");
        item.setIngredientsFromList(null);

        assertEquals("", item.getIngredients());

      }

      @Test
      // Test 12 - checks setIngredientsFromList can handle null list values
      void setIAllergensFromList_Null() {
        MenuItem item = new MenuItem();
        item.setAllergies("original");
        item.setAllergiesFromList(null);

        assertEquals("", item.getAllergies());
      }

      @Test
      // Test 13 - testing adding items with setters
      void testAddingItemsWithSetters() {
        MenuItem item = new MenuItem();
        item.setName("Burger");
        item.setDescription("Beef Burger");
        item.setPrice(10.00);
        item.setCategory(MenuCategory.MAIN_COURSE);
        item.setAvailable(true);
        item.setQuantity(2);
        item.setIngredients("Beef, lettuce, tomato, mayo");
        item.setAllergies("gluten");

        assertEquals("Burger", item.getName());
        assertEquals("Beef Burger", item.getDescription());
        assertEquals(10.00, item.getPrice());
        assertEquals(MenuCategory.MAIN_COURSE, item.getCategory());
        assertTrue(item.isAvailable());
        assertEquals("Beef, lettuce, tomato, mayo", item.getIngredients());
        assertEquals("gluten", item.getAllergies());
      }

      @Test
      // Test 14 - updating item details
      void testUpdateItem() {
        MenuItem item = new MenuItem("Pizza", "Cheese", 15.00, MenuCategory.MAIN_COURSE);

        item.setName("Maghaerita");
        item.setDescription("Cheese Pizza with fresh tomato sauce and basil");
        item.setPrice(12.00);
        item.setCategory(MenuCategory.MAIN_COURSE);
        item.setIngredients("tomato sauce, cheese, basil");
        item.setAllergies("dairy");

        assertEquals("Maghaerita", item.getName());
        assertEquals("Cheese Pizza with fresh tomato sauce and basil", item.getDescription());
        assertEquals(12.00, item.getPrice());
        assertEquals(MenuCategory.MAIN_COURSE, item.getCategory());
        assertEquals("tomato sauce, cheese, basil", item.getIngredients());
        assertEquals("dairy", item.getAllergies());
      }

      @Test
      // Test 15 - updating availability
      void testAvailability() {
        MenuItem item = new MenuItem("Pizza", "Cheese", 15.00, MenuCategory.MAIN_COURSE);

        assertTrue(item.isAvailable());

        item.setAvailable(false);
        assertFalse(item.isAvailable());

        // item available again
        item.setAvailable(true);
        assertTrue(item.isAvailable());
      }
}
