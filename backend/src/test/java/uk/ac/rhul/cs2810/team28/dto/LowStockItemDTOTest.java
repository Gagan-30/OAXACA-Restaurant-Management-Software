package uk.ac.rhul.cs2810.team28.dto;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import static org.junit.jupiter.api.Assertions.*;

//Test class for the LowStockItemDTO data transfer object.
public class LowStockItemDTOTest {

  // TEST 1: Default constructor
  @Test
  void defaultConstructorTest() {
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
  
  //TEST 3: Test constuctor with MenuItem taken as a parameter
  @Test
  void menuItemParameterConstructorTest() {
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
  
  //TEST 4: Test constuctor with MenuItem taken as a parameter with certain null attributes
  @Test
  void nullConstructorTest() {
    MenuItem menuItem = new MenuItem();
    menuItem.setQuantity(null);
    menuItem.setLowStockThreshold(null);
    LowStockItemDTO dto = new LowStockItemDTO(menuItem);
      
    assertEquals("MENU", dto.getCategory());        //category should be "MENU" if item.category is null
    assertEquals(0, dto.getStockLevel());           //stock level should be 0 if item.getquantity is null
    assertEquals(10, dto.getLowStockThreshold());   //low stock threshold should be 10 if category is null
  }
  
  //TEST 6: Setters test
  @Test
  void settersTest() {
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
