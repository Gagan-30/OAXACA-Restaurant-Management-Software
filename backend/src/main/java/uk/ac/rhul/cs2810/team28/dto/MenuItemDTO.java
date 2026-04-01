package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

/**
 * Data Transfer Object (DTO) for menu items.
 */
public class MenuItemDTO {

    private Long id;
    private String name;
    private double price;
    private Double bulkCostPrice;
    private boolean available;
    private String category;
    private Integer quantity;
    private Integer lowStockThreshold;
    private double costPrice;
    private int quantityPerBulk;
    private double unitCostPrice;
    private double sellingPrice;
    private double profitMargin;
    private double totalProfitRealized;
    private int totalQuantitySold;
    private Integer estimatedCookingTime;

    /**
     * Constructor for creating a new menu item DTO.
     */
    public MenuItemDTO() {
    }

    /**
     * Creates a new menu item DTO from a MenuItem entity.
     *
     * @param item MenuItem entity
     */
    public MenuItemDTO(MenuItem item) {
        this.id = item.getId();
        this.name = item.getName();
        this.price = item.getPrice();
        this.bulkCostPrice = item.getBulkCostPrice();
        this.available = item.isAvailable();
        this.category = item.getCategory() != null ? item.getCategory().name() : null;
        this.quantity = item.getQuantity();
        this.lowStockThreshold = item.getLowStockThreshold();
        this.costPrice = item.getCostPrice();
        this.quantityPerBulk = item.getQuantityPerBulk();
        this.unitCostPrice = item.getUnitCostPrice();
        this.sellingPrice = item.getSellingPrice();
        this.profitMargin = item.getProfitMargin();
        this.totalProfitRealized = item.getTotalProfitRealized();
        this.totalQuantitySold = item.getTotalQuantitySold();
        this.estimatedCookingTime = item.getEstimatedCookingTime();
    }

    /**
     * Gets the item ID.
     *
     * @return item ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the item ID.
     *
     * @param id item ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the item name.
     *
     * @return item name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the item name.
     *
     * @param name item name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the item price.
     *
     * @return item price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Sets the item price.
     *
     * @param price item price
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Gets the bulk cost price.
     *
     * @return bulk cost price
     */
    public Double getBulkCostPrice() {
        return bulkCostPrice;
    }

    /**
     * Sets the bulk cost price.
     *
     * @param bulkCostPrice bulk cost price
     */
    public void setBulkCostPrice(Double bulkCostPrice) {
        this.bulkCostPrice = bulkCostPrice;
    }

    /**
     * Checks if the item is available.
     *
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Sets the availability status.
     *
     * @param available availability status
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Gets the item category.
     *
     * @return item category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the item category.
     *
     * @param category item category
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Gets the item quantity.
     *
     * @return item quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the item quantity.
     *
     * @param quantity item quantity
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
        return lowStockThreshold;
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
     * Gets the cost price.
     *
     * @return cost price
     */
    public double getCostPrice() {
        return costPrice;
    }

    /**
     * Sets the cost price.
     *
     * @param costPrice cost price
     */
    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    /**
     * Gets the quantity per bulk.
     *
     * @return quantity per bulk
     */
    public int getQuantityPerBulk() {
        return quantityPerBulk;
    }

    /**
     * Sets the quantity per bulk.
     *
     * @param quantityPerBulk quantity per bulk
     */
    public void setQuantityPerBulk(int quantityPerBulk) {
        this.quantityPerBulk = quantityPerBulk;
    }

    /**
     * Gets the unit cost price.
     *
     * @return unit cost price
     */
    public double getUnitCostPrice() {
        return unitCostPrice;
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
        return sellingPrice;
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
        return profitMargin;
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
    public double getTotalProfitRealized() {
        return totalProfitRealized;
    }

    /**
     * Sets the total profit realized.
     *
     * @param totalProfitRealized total profit realized
     */
    public void setTotalProfitRealized(double totalProfitRealized) {
        this.totalProfitRealized = totalProfitRealized;
    }

    /**
     * Gets the total quantity sold.
     *
     * @return total quantity sold
     */
    public int getTotalQuantitySold() {
        return totalQuantitySold;
    }

    /**
     * Sets the total quantity sold.
     *
     * @param totalQuantitySold total quantity sold
     */
    public void setTotalQuantitySold(int totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }

    /**
     * Gets the estimated cooking time.
     *
     * @return estimated cooking time
     */
    public Integer getEstimatedCookingTime() {
        return estimatedCookingTime;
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
