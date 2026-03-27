package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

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

    public LowStockItemDTO() {
    }

    public LowStockItemDTO(InventoryItem item) {
        this.id = item.getId();
        this.name = item.getName();
        this.stockLevel = item.getStockLevel();
        this.lowStockThreshold = item.getLowStockThreshold();
        this.unit = item.getUnit();
        this.category = item.getCategory();
        this.reorderQuantity = item.getReorderQuantity();
        this.supplier = item.getSupplier();
        this.available = true; // Inventory items are generally considered available if in the system

        // Calculate threshold percentage
        if (item.getLowStockThreshold() != null && item.getLowStockThreshold() > 0) {
            this.percentageOfThreshold = (int) ((double) item.getStockLevel() / item.getLowStockThreshold() * 100);
        }
    }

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

    // Getters and setters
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

    public Integer getStockLevel() {
        return stockLevel;
    }

    public void setStockLevel(Integer stockLevel) {
        this.stockLevel = stockLevel;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getReorderQuantity() {
        return reorderQuantity;
    }

    public void setReorderQuantity(Integer reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public int getPercentageOfThreshold() {
        return percentageOfThreshold;
    }

    public void setPercentageOfThreshold(int percentageOfThreshold) {
        this.percentageOfThreshold = percentageOfThreshold;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}