package uk.ac.rhul.cs2810.team28;

import java.util.ArrayList;
import java.util.List;

public class MenuItem {
  private Long id;
  private String name;
  private String description;
  private double price;
  private boolean available = true;
  private String category; // Starter,main or dessert
  private Integer displayOrder;

  private Integer quantity;

  private String ingredients;
  private String allergies;

  public MenuItem() {

  }

  public MenuItem(String name, String description, double price, String category) {
    this.name = name;
    this.description = description;
    this.price = price;
    this.category = category;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public double getPrice() {
    return price;
  }

  public void setPrice(double price) {
    this.price = price;
  }

  public boolean isAvailable() {
    return available;
  }

  public void setAvailable(boolean available) {
    this.available = available;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public Integer getDisplayOrder() {
    return displayOrder;
  }

  public void setDisplayOrder(Integer displayOrder) {
    this.displayOrder = displayOrder;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public String getIngredients() {
    return ingredients;
  }

  public void setIngredients(String ingredients) {
    this.ingredients = ingredients;
  }

  public String getAllergies() {
    return allergies;
  }

  public void setAllergies(String allergies) {
    this.allergies = allergies;
  }

  public boolean isInStock() {
    if (!available) {
      return false;
    }

    if (quantity != null) {
      return quantity > 0;
    }

    return true;
  }

  public List<String> getIngredientsList() {
    List<String> list = new ArrayList<>();
    if (ingredients != null && !ingredients.isEmpty()) {
      String[] items = ingredients.split(",");
      for (String item : items) {
        list.add(item.trim());
      }
    }
    return list;
  }

  public List<String> getAllergiesList() {
    List<String> list = new ArrayList<>();
    if (allergies != null && !allergies.isEmpty()) {
      String[] items = allergies.split(",");
      for (String item : items) {
        list.add(item.trim());
      }
    }
    return list;
  }

  public void setIngredientsFromList(List<String> ingredientsList) {
    if (ingredientsList == null || ingredientsList.isEmpty()) {
      this.ingredients = "";
    } else {
      this.ingredients = String.join(", ", ingredientsList);
    }
  }

  public void setAllergyFromList(List<String> allergiesList) {
    if (allergiesList == null || allergiesList.isEmpty()) {
      this.allergies = "";
    } else {
      this.allergies = String.join(", ", allergiesList);
    }

  }
}
