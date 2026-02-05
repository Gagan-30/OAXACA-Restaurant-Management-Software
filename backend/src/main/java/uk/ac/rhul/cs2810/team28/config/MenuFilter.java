package uk.ac.rhul.cs2810.team28.config;

import java.util.ArrayList;
import java.util.List;

public class MenuFilter {
  public static List<MenuItem> filterByCategory(List<MenuItem> menuItems, Category category) {
    List<MenuItem> filteredItems = new ArrayList<>();
    
    for (MenuItem item : menuItems) {
      if (item.getCategory() == category) {
        filteredItems.add(item);
      }
    }
    
    return filtered items;
  }

}
