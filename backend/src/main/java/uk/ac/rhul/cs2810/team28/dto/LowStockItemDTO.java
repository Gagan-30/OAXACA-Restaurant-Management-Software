package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

/**
 * Data Transfer Object (DTO) for low stock items.
 */
public class LowStockItemDTO {

    private Long id;
    private String name;
    private Integer stockLevel;
    private Integer lowStockThreshold;
    private String unit;
    private String category;
    private Integer reorderQuantity;
    private String supplier;
    private int percentageOfThreshold;
    private boolean available;

    /**
     * Creates a new low stock item DTO.
     */
    public LowStockItemDTO() {
    }

    /**
     * Creates a new low stock item DTO from a menu item.
     *
     * @param item menu item
     */
    public LowStockItemDTO(MenuItem item) {

        this.id = item.getId();
        this.name = item.getName();
        this.stockLevel = item.getQuantity() != null ? item.getQuantity() : 0;
        this.lowStockThreshold = item.getLowStockThreshold() != null ? item.getLowStockThreshold() : 10;
        this.unit = "units"; // for menu items
        this.category = item.getCategory() != null ? item.getCategory().name() : "MENU";
        this.percentageOfThreshold = (int) ((double) this.stockLevel / this.lowStockThreshold * 100);
        this.available = item.isAvailable();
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
     * Gets the stock level.
     *
     * @return stock level
     */
    public Integer getStockLevel() {
        return stockLevel;
    }

    /**
     * Sets the stock level.
     *
     * @param stockLevel stock level
     */
    public void setStockLevel(Integer stockLevel) {
        this.stockLevel = stockLevel;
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
     * Gets the unit of measurement.
     *
     * @return unit of measurement
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Sets the unit of measurement.
     *
     * @param unit unit of measurement
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /**
     * Gets the category.
     *
     * @return category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the category.
     *
     * @param category category
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Gets the reorder quantity.
     *
     * @return reorder quantity
     */
    public Integer getReorderQuantity() {
        return reorderQuantity;
    }

    /**
     * Sets the reorder quantity.
     *
     * @param reorderQuantity reorder quantity
     */
    public void setReorderQuantity(Integer reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }

    /**
     * Gets the supplier.
     *
     * @return supplier
     */
    public String getSupplier() {
        return supplier;
    }

    /**
     * Sets the supplier.
     *
     * @param supplier supplier
     */
    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    /**
     * Gets the percentage of threshold.
     *
     * @return percentage of threshold
     */
    public int getPercentageOfThreshold() {
        return percentageOfThreshold;
    }

    /**
     * Sets the percentage of threshold.
     *
     * @param percentageOfThreshold percentage of threshold
     */
    public void setPercentageOfThreshold(int percentageOfThreshold) {
        this.percentageOfThreshold = percentageOfThreshold;
    }

    /**
     * Gets the availability status.
     *
     * @return availability status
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
}