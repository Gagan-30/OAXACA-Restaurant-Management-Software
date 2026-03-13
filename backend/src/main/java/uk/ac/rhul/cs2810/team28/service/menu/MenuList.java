package uk.ac.rhul.cs2810.team28.service.menu;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;

/**
 * Service responsible for maintaining an in-memory list of menu items.
 */
@Service
public class MenuList {
  /**
   * Repository used to load and save MenuItem entities.
   */
  private final MenuItemRepository menuRepository;
  /**
   * In-memory list of menu items, populated at startup.
   */
  private List<MenuItem> menuItems = new ArrayList<>();

  /**
   * Constructor
   * 
   * @param menuRepository repository used to access menu items in database.
   */
  public MenuList(MenuItemRepository menuRepository) {
    this.menuRepository = menuRepository;
  }

  /**
   * Loads all menu items from the database when the application starts.
   * 
   */
  @PostConstruct
  public void loadMenuFromDatabase() {
    menuRepository.findAll().forEach(menuItems::add);
  }

  /**
   * Returns the in-memory list of menu items.
   * 
   * @return List of menu Item objects
   */
  public List<MenuItem> getMenuItems() {
    return menuItems;
  }

  /**
   * Persists the current in-memory menu list back to the database.
   */
  public void persistMenuItem() {
    menuRepository.saveAll(menuItems);
  }

}