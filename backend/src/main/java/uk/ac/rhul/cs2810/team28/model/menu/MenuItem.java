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

    /**
     * Gets the menu item ID.
     *
     * @return menu item ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the menu item ID.
     *
     * @param id menu item ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the menu item name.
     *
     * @return menu item name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the menu item name.
     *
     * @param name menu item name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the menu item price.
     *
     * @return menu item price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Sets the menu item price.
     *
     * @param price menu item price
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Gets the bulk cost price.
     *
     * @return bulk cost price
     */
    public double getBulkCostPrice() {
        return bulkCostPrice != null ? bulkCostPrice : 0.0;
    }

    /**
     * Sets the bulk cost price.
     *
     * @param bulkCostPrice bulk cost price
     */
    public void setBulkCostPrice(Double bulkCostPrice) {
        this.bulkCostPrice = bulkCostPrice != null ? bulkCostPrice : 0.0;
    }

    /**
     * Gets the quantity per bulk purchase.
     *
     * @return quantity per bulk purchase
     */
    public Integer getQuantityPerBulkPurchase() {
        return quantityPerBulkPurchase;
    }

    /**
     * Sets the quantity per bulk purchase.
     *
     * @param quantityPerBulkPurchase quantity per bulk purchase
     */
    public void setQuantityPerBulkPurchase(Integer quantityPerBulkPurchase) {
        this.quantityPerBulkPurchase = quantityPerBulkPurchase;
    }

    /**
     * Checks if the menu item is available.
     *
     * @return true if menu item is available
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Sets the availability of the menu item.
     *
     * @param available availability of the menu item
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Gets the menu item category.
     *
     * @return menu item category
     */
    public MenuCategory getCategory() {
        return category;
    }

    /**
     * Sets the menu item category.
     *
     * @param category menu item category
     */
    public void setCategory(MenuCategory category) {
        this.category = category;
    }

    /**
     * Gets the display order.
     *
     * @return display order
     */
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /**
     * Sets the display order.
     *
     * @param displayOrder display order
     */
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    /**
     * Gets the quantity.
     *
     * @return quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity.
     *
     * @param quantity quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets the low stock threshold.
     *
     * @return low stock threshold
     */
    public Integer getLowStockThreshold() {
        return lowStockThreshold != null ? lowStockThreshold : 10;
    }

    /**
     * Sets the low stock threshold.
     *
     * @param lowStockThreshold low stock threshold
     */
    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    /**
     * Gets the ingredients.
     *
     * @return ingredients
     */
    public String getIngredients() {
        return ingredients;
    }

    /**
     * Sets the ingredients.
     *
     * @param ingredients ingredients
     */
    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    /**
     * Gets the allergies.
     *
     * @return allergies
     */
    public String getAllergies() {
        return allergies;
    }

    /**
     * Gets the extra ingredients.
     *
     * @return extra ingredients
     */
    public String getExtraIngredients() {
        return extraIngredients;
    }

    /**
     * Sets the extra ingredients.
     *
     * @param extraIngredients extra ingredients
     */
    public void setExtraIngredients(String extraIngredients) {
        this.extraIngredients = extraIngredients;
    }

    /**
     * Sets the allergies.
     *
     * @param allergies allergies
     */
    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    /**
     * Sets the allergens.
     * 
     * @param allergens allergens
     */
    public void setAllergens(List<String> allergens) {
        setAllergiesFromList(allergens);
    }

    private Integer calories;

    /**
     * Gets the calories.
     * 
     * @return calories
     */
    public Integer getCalories() {
        return calories;
    }

    /**
     * Sets the calories.
     * 
     * @param calories calories
     */
    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    /**
     * Checks if the menu item is vegetarian.
     * 
     * @return true if menu item is vegetarian
     */
    public boolean isVegetarian() {
        return vegetarian;
    }

    /**
     * Sets the vegetarian status.
     * 
     * @param vegetarian vegetarian status
     */
    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    /**
     * Checks if the menu item is halal.
     * 
     * @return true if menu item is halal
     */
    public boolean isHalal() {
        return halal != null && halal;
    }

    /**
     * Sets the halal status.
     * 
     * @param halal halal status
     */
    public void setHalal(Boolean halal) {
        this.halal = halal;
    }

    /**
     * Checks if the menu item is gluten-free.
     * 
     * @return true if menu item is gluten-free
     */
    public boolean isGlutenFree() {
        return glutenFree != null && glutenFree;
    }

    /**
     * Sets the gluten-free status.
     * 
     * @param glutenFree gluten-free status
     */
    public void setGlutenFree(Boolean glutenFree) {
        this.glutenFree = glutenFree;
    }

    /**
     * Checks if the menu item is dairy-free.
     * 
     * @return true if menu item is dairy-free
     */
    public boolean isDairyFree() {
        return dairyFree != null && dairyFree;
    }

    /**
     * Sets the dairy-free status.
     * 
     * @param dairyFree dairy-free status
     */
    public void setDairyFree(Boolean dairyFree) {
        this.dairyFree = dairyFree;
    }

    /**
     * Gets the image URL.
     * 
     * @return image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the image URL.
     * 
     * @param imageUrl image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Gets the cost price.
     * 
     * @return cost price
     */
    public double getCostPrice() {
        return costPrice != null ? costPrice : 0.0;
    }

    /**
     * Sets the cost price.
     * 
     * @param costPrice cost price
     */
    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
        this.unitCostPrice = (this.quantityPerBulk != null && this.quantityPerBulk > 0) 
            ? costPrice / this.quantityPerBulk 
            : costPrice;
    }

    /**
     * Gets the quantity per bulk purchase.
     * 
     * @return quantity per bulk purchase
     */
    public int getQuantityPerBulk() {
        return quantityPerBulk != null ? quantityPerBulk : 0;
    }

    /**
     * Sets the quantity per bulk purchase.
     * 
     * @param quantityPerBulk quantity per bulk purchase
     */
    public void setQuantityPerBulk(int quantityPerBulk) {
        this.quantityPerBulk = quantityPerBulk > 0 ? quantityPerBulk : 1;
        this.unitCostPrice = (double) this.costPrice / this.quantityPerBulk;
    }

    /**
     * Gets the unit cost price.
     * 
     * @return unit cost price
     */
    public double getUnitCostPrice() {
        return unitCostPrice != null ? unitCostPrice : 0.0;
    }

    /**
     * Sets the unit cost price.
     * 
     * @param unitCostPrice unit cost price
     */
    public void setUnitCostPrice(double unitCostPrice) {
        this.unitCostPrice = unitCostPrice;
    }

    /**
     * Gets the selling price.
     * 
     * @return selling price
     */
    public double getSellingPrice() {
        return sellingPrice != null ? sellingPrice : 0.0;
    }

    /**
     * Sets the selling price.
     * 
     * @param sellingPrice selling price
     */
    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    /**
     * Gets the profit margin.
     * 
     * @return profit margin
     */
    public double getProfitMargin() {
        return profitMargin != null ? profitMargin : 0.0;
    }

    /**
     * Sets the profit margin.
     * 
     * @param profitMargin profit margin
     */
    public void setProfitMargin(double profitMargin) {
        this.profitMargin = profitMargin;
    }

    /**
     * Gets the total profit realized.
     * 
     * @return total profit realized
     */
    public Double getTotalProfitRealized() {
        return totalProfitRealized != null ? totalProfitRealized : 0.0;
    }

    /**
     * Sets the total profit realized.
     * 
     * @param totalProfitRealized total profit realized
     */
    public void setTotalProfitRealized(Double totalProfitRealized) {
        this.totalProfitRealized = totalProfitRealized;
    }

    /**
     * Gets the total quantity sold.
     * 
     * @return total quantity sold
     */
    public Integer getTotalQuantitySold() {
        return totalQuantitySold != null ? totalQuantitySold : 0;
    }

    /**
     * Sets the total quantity sold.
     * 
     * @param totalQuantitySold total quantity sold
     */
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

    /**
     * Extra ingredients separated by commas are added onto a list.
     *
     * @return the list of extra ingredients, empty if no extra ingredients
     */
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

    /**
     * Sets extra ingredients from a list into comma separated.
     *
     * @param extraIngredientsList the list of extra ingredients to set
     */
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

    /**
     * Gets the estimated cooking time.
     * 
     * @return estimated cooking time
     */
    public Integer getEstimatedCookingTime() {
        return estimatedCookingTime != null ? estimatedCookingTime : 10;
    }

    /**
     * Sets the estimated cooking time.
     * 
     * @param estimatedCookingTime estimated cooking time
     */
    public void setEstimatedCookingTime(Integer estimatedCookingTime) {
        this.estimatedCookingTime = estimatedCookingTime;
    }
}
