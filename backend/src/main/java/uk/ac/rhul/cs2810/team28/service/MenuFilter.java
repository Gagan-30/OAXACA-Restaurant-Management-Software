package uk.ac.rhul.cs2810.team28.config.service;

import java.util.ArrayList;
import java.util.List;

import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.model.MenuCategory;

public class MenuFilter {
  public static List<MenuItem> filterByCategory(List<MenuItem> menuItems, MenuCategory category) {
    List<MenuItem> filteredItems = new ArrayList<>();
    for (MenuItem item : menuItems) {
      if (item.getCategory() == category) {
        filteredItems.add(item);
      }
    }
    return filteredItems;
  }
}
