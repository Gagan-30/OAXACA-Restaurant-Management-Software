package uk.ac.rhul.cs2810.team28.service.menu;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import org.mockito.Mockito;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;

public class MenuListTest {
  //mock repository  
  private MenuItemRepository mockRepository;
  
  private MenuList menuList;
  
  /**
   * runs before each test
   * 
   * create a mock repository
   * 
   * allows tests to be faster and more reliable
   * 
   * ensures we only test MenuList
   */
  @BeforeEach
  public void setUp() {
    mockRepository = Mockito.mock(MenuItemRepository.class);
    menuList = new MenuList(mockRepository);
  }
  
  //Test loading menu item from database into memory
  @Test
  public void testLoadMenuFromDatabase() {
    MenuItem item1 = new MenuItem("Taco", 6.0, MenuCategory.MAIN_COURSE);
    MenuItem item2 = new MenuItem("Ice Cream", 3.0, MenuCategory.DESSERT);
    
    when(mockRepository.findAll()).thenReturn(Arrays.asList(item1, item2));
    
    menuList.loadMenuFromDatabase();
    
    List<MenuItem> result = menuList.getMenuItems();
    
    assertEquals(2, result.size());
    assertTrue(result.contains(item1));
    assertTrue(result.contains(item2));
  }
  
  // tests list is empty before loading database
  @Test
  public void testGetMenuItemsIsEmpty() {
    List<MenuItem> result = menuList.getMenuItems();
    assertTrue(result.isEmpty());
    }
  
  //test itemsin memory are saved back to the database.
  @Test
  public void testPersistMenuItem() {
    MenuItem item1 = new MenuItem("Burrito", 7, MenuCategory.MAIN_COURSE);
    
    menuList.getMenuItems().add(item1);
    
    menuList.persistMenuItem();
    
    verify(mockRepository, times(1)).saveAll(menuList.getMenuItems());
  }

}