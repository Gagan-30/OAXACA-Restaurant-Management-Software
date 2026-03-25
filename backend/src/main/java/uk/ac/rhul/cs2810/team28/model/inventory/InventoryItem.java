package uk.ac.rhul.cs2810.team28.model.inventory;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_item")
public class InventoryItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "stock_level", nullable = false)
    private Integer stockLevel;
    
    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold;
    
    @Column(name = "unit")
    private String unit; // e.g., "kg", "liters", "pieces"
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "supplier")
    private String supplier;
    
    @Column(name = "reorder_quantity")
    private Integer reorderQuantity;
    
    // Standard constructor
    public InventoryItem() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    // Constructor with all required fields
    public InventoryItem(String name, Integer stockLevel, Integer lowStockThreshold, String unit) {
        this.name = name;
        this.stockLevel = stockLevel;
        this.lowStockThreshold = lowStockThreshold;
        this.unit = unit;
        this.lastUpdated = LocalDateTime.now();
    }
    
    // Check if a given item is low on stock
    public boolean isLowStock() {
        return stockLevel <= lowStockThreshold;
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
        this.lastUpdated = LocalDateTime.now();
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
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getSupplier() {
        return supplier;
    }
    
    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }
    
    public Integer getReorderQuantity() {
        return reorderQuantity;
    }
    
    public void setReorderQuantity(Integer reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }
}