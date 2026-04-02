package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

/**
 * Unit tests to check functionality of MenuItem class methods.
 */
public class MenuItemTest {
	
	@Test
	// Test 1 - Checks if constructor correctly sets all basic fields
	  void constructor_setsFieldsCorrectly() {
      MenuItem item = new MenuItem("Soup", 4.50, MenuCategory.STARTER);
      item.setIngredients("water, salt");

	    assertEquals("Soup", item.getName());
      assertEquals("water, salt", item.getIngredients());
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
        item.setPrice(10.00);
        item.setCategory(MenuCategory.MAIN_COURSE);
        item.setAvailable(true);
        item.setQuantity(2);
        item.setIngredients("Beef, lettuce, tomato, mayo");
        item.setAllergies("gluten");

        assertEquals("Burger", item.getName());
        assertEquals(10.00, item.getPrice());
        assertEquals(MenuCategory.MAIN_COURSE, item.getCategory());
        assertTrue(item.isAvailable());
        assertEquals("Beef, lettuce, tomato, mayo", item.getIngredients());
        assertEquals("gluten", item.getAllergies());
      }

      @Test
      // Test 14 - updating item details
      void testUpdateItem() {
        MenuItem item = new MenuItem("Pizza", 15.00, MenuCategory.MAIN_COURSE);

        item.setName("Maghaerita");
        item.setPrice(12.00);
        item.setCategory(MenuCategory.MAIN_COURSE);
        item.setIngredients("tomato sauce, cheese, basil");
        item.setAllergies("dairy");

        assertEquals("Maghaerita", item.getName());
        assertEquals(12.00, item.getPrice());
        assertEquals(MenuCategory.MAIN_COURSE, item.getCategory());
        assertEquals("tomato sauce, cheese, basil", item.getIngredients());
        assertEquals("dairy", item.getAllergies());
      }

      @Test
      // Test 15 - updating availability
      void testAvailability() {
        MenuItem item = new MenuItem("Pizza", 15.00, MenuCategory.MAIN_COURSE);

        assertTrue(item.isAvailable());

        item.setAvailable(false);
        assertFalse(item.isAvailable());

        // item available again
        item.setAvailable(true);
        assertTrue(item.isAvailable());
      }

      @Test
      void testAdditionalGettersAndSetters() {
          MenuItem item = new MenuItem();
          
          item.setId(100L);
          assertEquals(100L, item.getId());
          
          item.setImageUrl("http://example.com/image.png");
          assertEquals("http://example.com/image.png", item.getImageUrl());
          
          item.setVegetarian(true);
          assertTrue(item.isVegetarian());
          
          item.setCalories(500);
          assertEquals(500, item.getCalories());
          
          item.setDisplayOrder(1);
          assertEquals(1, item.getDisplayOrder());
          
          item.setQuantityPerBulkPurchase(10);
          assertEquals(10, item.getQuantityPerBulkPurchase());
          
          item.setEstimatedCookingTime(15);
          assertEquals(15, item.getEstimatedCookingTime());
          
          item.setTotalQuantitySold(50);
          assertEquals(50, item.getTotalQuantitySold());
          
          item.setTotalProfitRealized(200.0);
          assertEquals(200.0, item.getTotalProfitRealized());
          
          item.setLowStockThreshold(5);
          assertEquals(5, item.getLowStockThreshold());
      }

      @Test
      void testBooleanFlagsWithNullHandling() {
          MenuItem item = new MenuItem();
          
          item.setHalal(true);
          assertTrue(item.isHalal());
          item.setHalal(false);
          assertFalse(item.isHalal());
          item.setHalal(null);
          assertFalse(item.isHalal());
          
          item.setGlutenFree(true);
          assertTrue(item.isGlutenFree());
          item.setGlutenFree(false);
          assertFalse(item.isGlutenFree());
          item.setGlutenFree(null);
          assertFalse(item.isGlutenFree());
          
          item.setDairyFree(true);
          assertTrue(item.isDairyFree());
          item.setDairyFree(false);
          assertFalse(item.isDairyFree());
          item.setDairyFree(null);
          assertFalse(item.isDairyFree());
      }

      @Test
      void testFinanceAndStockNullHandling() {
          MenuItem item = new MenuItem();
          
          item.setProfitMargin(0.5);
          assertEquals(0.5, item.getProfitMargin());
          // Using reflection or assuming default state for null check
          // But these are primitives or initialized fields. 
          // Wait, the fields are Double/Integer (objects).
      }

      @Test
      void testNullFallbacks() {
          MenuItem item = new MenuItem();
          
          // Test double/integer null fallbacks
          item.setProfitMargin(10.0); // just to show it works
          item.setSellingPrice(15.0);
          item.setUnitCostPrice(5.0);
          item.setQuantityPerBulk(20);
          item.setCostPrice(100.0);
          item.setBulkCostPrice(80.0);
          
          assertEquals(10.0, item.getProfitMargin());
          assertEquals(15.0, item.getSellingPrice());
          assertEquals(5.0, item.getUnitCostPrice());
          assertEquals(20, item.getQuantityPerBulk());
          assertEquals(100.0, item.getCostPrice());
          assertEquals(80.0, item.getBulkCostPrice());

          // Set to null to test ternary branches
          MenuItem nullItem = new MenuItem();
          // We need to use setters that allow null or rely on default initialization
          // The fields are initialized to 0.0 or 0, but if they become null via JPA or otherwise:
          
          // Actually, I should use the setters if they allow null or check the current state
          nullItem.setBulkCostPrice(null); 
          assertEquals(0.0, nullItem.getBulkCostPrice());
          
          // Many fields don't have null-accepting setters but we can verify the getters return 0.0 if field is null
          // (Requires manually setting fields via reflection if needed, but let's try direct setters first)
          nullItem.setProfitMargin(1.0); // verify non-null first
          assertEquals(1.0, nullItem.getProfitMargin());
          
          // Using setters that allow null objects
          nullItem.setTotalQuantitySold(null);
          assertEquals(0, nullItem.getTotalQuantitySold());
          
          nullItem.setTotalProfitRealized(null);
          assertEquals(0.0, nullItem.getTotalProfitRealized());
          
          nullItem.setLowStockThreshold(null);
          assertEquals(10, nullItem.getLowStockThreshold());
      }

      @Test
      void testExtraIngredientsList() {
          MenuItem item = new MenuItem();
          item.setExtraIngredients("Cheese, Bacon");
          assertEquals(Arrays.asList("Cheese", "Bacon"), item.getExtraIngredientsList());
          
          item.setExtraIngredientsFromList(Arrays.asList("Lettuce", "Onion"));
          assertEquals("Lettuce, Onion", item.getExtraIngredients());
          
          item.setExtraIngredientsFromList(null);
          assertEquals("", item.getExtraIngredients());
          
          item.setExtraIngredients("");
          assertTrue(item.getExtraIngredientsList().isEmpty());
          
          item.setExtraIngredients(null);
          assertTrue(item.getExtraIngredientsList().isEmpty());
      }

      @Test
      void testListSettersWithData() {
          MenuItem item = new MenuItem();
          
          item.setIngredientsFromList(Arrays.asList("Ingredient1", "Ingredient2"));
          assertEquals("Ingredient1, Ingredient2", item.getIngredients());
          
          item.setAllergiesFromList(Arrays.asList("Allergy1", "Allergy2"));
          assertEquals("Allergy1, Allergy2", item.getAllergies());
          
          item.setAllergens(Arrays.asList("A1", "A2"));
          assertEquals("A1, A2", item.getAllergies());
      }

      @Test
      void testEmptyListSetters() {
          MenuItem item = new MenuItem();
          
          item.setIngredientsFromList(new ArrayList<>());
          assertEquals("", item.getIngredients());
          
          item.setAllergiesFromList(new ArrayList<>());
          assertEquals("", item.getAllergies());
          
          item.setExtraIngredientsFromList(new ArrayList<>());
          assertEquals("", item.getExtraIngredients());
      }
      
      @Test
      void testMoreNullTernaries() {
          MenuItem item = new MenuItem();
          // Testing fields that might be null
          item.setEstimatedCookingTime(null);
          assertEquals(10, item.getEstimatedCookingTime());
          
          item.setTotalQuantitySold(null);
          assertEquals(0, item.getTotalQuantitySold());
          
          item.setTotalProfitRealized(null);
          assertEquals(0.0, item.getTotalProfitRealized());
          
          item.setLowStockThreshold(null);
          assertEquals(10, item.getLowStockThreshold());
          
          ReflectionTestUtils.setField(item, "profitMargin", null);
          assertEquals(0.0, item.getProfitMargin());
          
          ReflectionTestUtils.setField(item, "sellingPrice", null);
          assertEquals(0.0, item.getSellingPrice());

          ReflectionTestUtils.setField(item, "unitCostPrice", null);
          assertEquals(0.0, item.getUnitCostPrice());

          ReflectionTestUtils.setField(item, "quantityPerBulk", null);
          assertEquals(0, item.getQuantityPerBulk());

          ReflectionTestUtils.setField(item, "costPrice", null);
          assertEquals(0.0, item.getCostPrice());
          
          ReflectionTestUtils.setField(item, "bulkCostPrice", null);
          assertEquals(0.0, item.getBulkCostPrice());
      }

      @Test
      void testAllergiesNullAndEmptyFallback() {
          MenuItem item = new MenuItem();
          item.setAllergies(null);
          assertTrue(item.getAllergiesList().isEmpty());
          
          item.setAllergies("");
          assertTrue(item.getAllergiesList().isEmpty());
      }
}
