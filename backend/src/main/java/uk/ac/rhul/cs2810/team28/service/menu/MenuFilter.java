package uk.ac.rhul.cs2810.team28.service.menu;

import java.util.ArrayList;
import java.util.List;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;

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
  
  public static List<MenuItem> filterByAllergy(List<MenuItem> menuItems, List<String> allergies) {
    List<MenuItem> filteredItems = new ArrayList<>();
    
    for (MenuItem item : menuItems) {
      boolean containsAllergy = false;
      
      for (String allergy : allergies) {
        for (String itemAllergy : item.getAllergiesList()) {
          if (itemAllergy.equalsIgnoreCase(allergy)) {
            containsAllergy = true;
            break;
          }
        }
        if (containsAllergy) break;
      }
      if (!containsAllergy) {
        filteredItems.add(item);
      }
    }
    return filteredItems;
  }
}