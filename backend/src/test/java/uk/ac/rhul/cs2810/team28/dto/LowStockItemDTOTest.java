package uk.ac.rhul.cs2810.team28.dto;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import static org.junit.jupiter.api.Assertions.*;

//Test class for the LowStockItemDTO data transfer object.
public class LowStockItemDTOTest {

  // TEST 1: Default constructor
  @Test
  void DefaultConstructorTest() {
    LowStockItemDTO dto = new LowStockItemDTO();
    assertNull(dto.getId());
    assertNull(dto.getName());
    assertNull(dto.getStockLevel());
    assertNull(dto.getLowStockThreshold());
    assertNull(dto.getUnit());
    assertNull(dto.getCategory());
    assertNull(dto.getReorderQuantity());
    assertNull(dto.getSupplier());
    assertEquals(0, dto.getPercentageOfThreshold());
    assertFalse(dto.isAvailable());
  }
  
  // TEST 2: Test constuctor with InventoryItem taken as a parameter
  @Test
  void InventoryItemParameterConstructorTest() {
    InventoryItem inventoryItem = new InventoryItem();
    inventoryItem.setId(34516L);
    inventoryItem.setName("Chicken");
    inventoryItem.setStockLevel(50);
    inventoryItem.setLowStockThreshold(20);
    inventoryItem.setUnit("kg");
    inventoryItem.setCategory("MEAT");
    inventoryItem.setReorderQuantity(50);
    inventoryItem.setSupplier("chicken man");

    LowStockItemDTO dto = new LowStockItemDTO(inventoryItem);
    
    assertEquals(34516L, dto.getId());
    assertEquals("Chicken", dto.getName());
    assertEquals(50, dto.getStockLevel());
    assertEquals(20, dto.getLowStockThreshold());
    assertEquals("kg", dto.getUnit());
    assertEquals("MEAT", dto.getCategory());
    assertEquals(50, dto.getReorderQuantity());
    assertEquals("chicken man", dto.getSupplier());
    assertTrue(dto.isAvailable());
    assertEquals(250, dto.getPercentageOfThreshold()); // stock level 50 / stock threshold 20 * 100 = 250%
  }
  
  //TEST 3: Test constuctor with MenuItem taken as a parameter
  @Test
  void MenuItemParameterConstructorTest() {
    MenuItem menuItem = new MenuItem();
    menuItem.setId(10000L);
    menuItem.setName("Chicken Pizza");
    menuItem.setQuantity(4);
    menuItem.setLowStockThreshold(5);
    menuItem.setCategory(MenuCategory.MAIN_COURSE);
    menuItem.setAvailable(true);

    LowStockItemDTO dto = new LowStockItemDTO(menuItem);
    
    assertEquals(10000L, dto.getId());
    assertEquals("Chicken Pizza", dto.getName());
    assertEquals(4, dto.getStockLevel());
    assertEquals(5, dto.getLowStockThreshold());
    assertEquals("units", dto.getUnit());
    assertEquals("MAIN_COURSE", dto.getCategory()); //converts MenuCategory to string
    assertTrue(dto.isAvailable());
    assertEquals(80, dto.getPercentageOfThreshold()); // stock level 4 / stock threshold 5 * 100 = 80%
  }
  
  //TEST 4: Test constuctors with MenuItem and InventoryItem taken as a parameters with certain null attributes
  @Test
  void NullConstructorTest() {
    MenuItem menuItem = new MenuItem();
    menuItem.setQuantity(null);
    menuItem.setLowStockThreshold(null);
    LowStockItemDTO dto = new LowStockItemDTO(menuItem);
      
    assertEquals("MENU", dto.getCategory());        //category should be "MENU" if item.category is null
    assertEquals(0, dto.getStockLevel());           //stock level should be 0 if item.getquantity is null
    assertEquals(10, dto.getLowStockThreshold());   //low stock threshold should be 10 if category is null
    
    InventoryItem inventoryItem = new InventoryItem();
    LowStockItemDTO dto2 = new LowStockItemDTO(inventoryItem);
    assertEquals(0, dto2.getPercentageOfThreshold());
  }
  
  //TEST 5: Testing percentage of threshold edge cases
  @Test
  void PercentageOfThresholdEdgeCasesTest() {
    InventoryItem item = new InventoryItem();
    item.setStockLevel(0);
    item.setLowStockThreshold(10);
    
    LowStockItemDTO dto = new LowStockItemDTO(item);
    
    assertEquals(0, dto.getPercentageOfThreshold());
    
    //zero threshold shouldnt divide by zero stock level
    item.setLowStockThreshold(0);
    LowStockItemDTO dto2 = new LowStockItemDTO(item);
    
    assertEquals(0, dto.getPercentageOfThreshold());
  }
  
  //TEST 6: Setters test
  @Test
  void SettersTest() {
    LowStockItemDTO dto = new LowStockItemDTO();
    dto.setId(1L);
    dto.setName("Item");
    dto.setStockLevel(20);
    dto.setLowStockThreshold(10);
    dto.setUnit("liters");
    dto.setCategory("BEVERAGE");
    dto.setReorderQuantity(100);
    dto.setSupplier("item man");
    dto.setPercentageOfThreshold(200);
    dto.setAvailable(false);
    
    assertEquals(1L, dto.getId());
    assertEquals("Item", dto.getName());
    assertEquals(20, dto.getStockLevel());
    assertEquals(10, dto.getLowStockThreshold());
    assertEquals("liters", dto.getUnit());
    assertEquals("BEVERAGE", dto.getCategory());
    assertEquals(100, dto.getReorderQuantity());
    assertEquals("item man", dto.getSupplier());
    assertEquals(200, dto.getPercentageOfThreshold());
    assertFalse(dto.isAvailable());
  }
  
}
