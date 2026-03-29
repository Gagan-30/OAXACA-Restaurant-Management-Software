package uk.ac.rhul.cs2810.team28.model.menu;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * A menu Item that represents items that can be ordered from the menu.
 */
@Entity
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    @Column(name = "bulk_cost_price")
    private Double bulkCostPrice = 0.0;

    @Column(name = "quantity_per_bulk_purchase")
    private Integer quantityPerBulkPurchase;
    private boolean available = true;

    @Column(name = "category")
    @Enumerated(EnumType.STRING)
    private MenuCategory category; // Starter,main or dessert

    private Integer displayOrder;
    private Integer quantity = 0;
    @Column(name = "low_stock_threshold")
    private Integer lowStockThreshold = 10;
    private String ingredients;
    private String extraIngredients;
    private String allergies;
    private boolean vegetarian;
    private Boolean halal = false;
    @Column(name = "gluten_free")
    private Boolean glutenFree = false;
    @Column(name = "dairy_free")
    private Boolean dairyFree = false;
    @Column(name = "image_url", insertable = true, updatable = true)
    private String imageUrl;

    // cost
    @Column(name = "cost_price")
    @JsonAlias("bulkCostPrice")
    @JsonProperty("costPrice")
    private Double costPrice = 0.0;
    @Column(name = "quantity_per_bulk")
    private Integer quantityPerBulk = 0;
    @Column(name = "unit_cost_price")
    private Double unitCostPrice = 0.0;
    @Column(name = "selling_price")
    private Double sellingPrice = 0.0;
    @Column(name = "profit_margin")
    private Double profitMargin = 0.0;
    @Column(name = "total_profit_realized")
    private Double totalProfitRealized = 0.0;
    @Column(name = "total_quantity_sold")
    private Integer totalQuantitySold = 0;

    @Column(name = "estimated_cooking_time")
    private Integer estimatedCookingTime = 10;

    /**
     * Default constructor, creates an empty object.
     */
    public MenuItem() {

    }

    /**
     * Menu item constructor.
     *
     * @param name     the name of the item
     * @param price    the price of an item
     * @param category the type (starter,main or dessert)
     */

    public MenuItem(String name, double price, MenuCategory category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    // getters and setters for the fields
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getBulkCostPrice() {
        return bulkCostPrice != null ? bulkCostPrice : 0.0;
    }

    public void setBulkCostPrice(Double bulkCostPrice) {
        this.bulkCostPrice = bulkCostPrice != null ? bulkCostPrice : 0.0;
    }

    public Integer getQuantityPerBulkPurchase() {
        return quantityPerBulkPurchase;
    }

    public void setQuantityPerBulkPurchase(Integer quantityPerBulkPurchase) {
        this.quantityPerBulkPurchase = quantityPerBulkPurchase;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        // Enforce: cannot be available if quantity is 0 or less
        if (available && this.quantity != null && this.quantity <= 0) {
            this.available = false;
        } else {
            this.available = available;
        }
    }

    public MenuCategory getCategory() {
        return category;
    }

    public void setCategory(MenuCategory category) {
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
        if (this.quantity != null && this.quantity <= 0) {
            this.available = false;
        }
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold != null ? lowStockThreshold : 10;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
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

    public String getExtraIngredients() {
        return extraIngredients;
    }

    public void setExtraIngredients(String extraIngredients) {
        this.extraIngredients = extraIngredients;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public void setAllergens(List<String> allergens) {
        setAllergiesFromList(allergens);
    }

    private Integer calories;

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public boolean isHalal() {
        return halal != null && halal;
    }

    public void setHalal(Boolean halal) {
        this.halal = halal;
    }

    public boolean isGlutenFree() {
        return glutenFree != null && glutenFree;
    }

    public void setGlutenFree(Boolean glutenFree) {
        this.glutenFree = glutenFree;
    }

    public boolean isDairyFree() {
        return dairyFree != null && dairyFree;
    }

    public void setDairyFree(Boolean dairyFree) {
        this.dairyFree = dairyFree;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getCostPrice() {
        return costPrice != null ? costPrice : 0.0;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public int getQuantityPerBulk() {
        return quantityPerBulk != null ? quantityPerBulk : 0;
    }

    public void setQuantityPerBulk(int quantityPerBulk) {
        this.quantityPerBulk = quantityPerBulk;
    }

    public double getUnitCostPrice() {
        return unitCostPrice != null ? unitCostPrice : 0.0;
    }

    public void setUnitCostPrice(double unitCostPrice) {
        this.unitCostPrice = unitCostPrice;
    }

    public double getSellingPrice() {
        return sellingPrice != null ? sellingPrice : 0.0;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public double getProfitMargin() {
        return profitMargin != null ? profitMargin : 0.0;
    }

    public void setProfitMargin(double profitMargin) {
        this.profitMargin = profitMargin;
    }

    public Double getTotalProfitRealized() {
        return totalProfitRealized != null ? totalProfitRealized : 0.0;
    }

    public void setTotalProfitRealized(Double totalProfitRealized) {
        this.totalProfitRealized = totalProfitRealized;
    }

    public Integer getTotalQuantitySold() {
        return totalQuantitySold != null ? totalQuantitySold : 0;
    }

    public void setTotalQuantitySold(Integer totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }

    /**
     * Checks if the item is in stock.
     *
     * @return true if item is available (quantity>0)
     */
    public boolean isInStock() {
        if (!available) {
            return false;
        }

        if (quantity != null) {
            return quantity > 0;
        }

        return true;
    }

    /**
     * Ingredients separated by commas are added onto a list.
     *
     * @return the list of ingredients, empty if no ingredients
     *
     */
    @JsonProperty("ingredientsList")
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

    /**
     * Allergies separated by commas are added onto a list.
     *
     * @return the list of allergies, empty if no allergies
     */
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

    @JsonProperty("extraIngredientsList")
    public List<String> getExtraIngredientsList() {
        List<String> list = new ArrayList<>();
        if (extraIngredients != null && !extraIngredients.isEmpty()) {
            String[] items = extraIngredients.split(",");
            for (String item : items) {
                list.add(item.trim());
            }
        }
        return list;
    }

    /**
     * Sets ingredients from a list into comma separated.
     *
     * @param ingredientsList the list of ingredients to set
     */
    @JsonProperty("ingredientsList")
    public void setIngredientsFromList(List<String> ingredientsList) {
        if (ingredientsList == null || ingredientsList.isEmpty()) {
            this.ingredients = "";
        } else {
            this.ingredients = String.join(", ", ingredientsList);
        }
    }

    @JsonProperty("extraIngredientsList")
    public void setExtraIngredientsFromList(List<String> extraIngredientsList) {
        if (extraIngredientsList == null || extraIngredientsList.isEmpty()) {
            this.extraIngredients = "";
        } else {
            this.extraIngredients = String.join(", ", extraIngredientsList);
        }
    }

    /**
     * Sets allergies from a list into comma separated.
     *
     * @param allergiesList the list of allergies to set
     */
    @JsonProperty("allergiesList")
    public void setAllergiesFromList(List<String> allergiesList) {
        if (allergiesList == null || allergiesList.isEmpty()) {
            this.allergies = "";
        } else {
            this.allergies = String.join(", ", allergiesList);
        }
    }

    public Integer getEstimatedCookingTime() {
        return estimatedCookingTime != null ? estimatedCookingTime : 10;
    }

    public void setEstimatedCookingTime(Integer estimatedCookingTime) {
        this.estimatedCookingTime = estimatedCookingTime;
    }
}
