package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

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

    public MenuItemDTO() {
    }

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

    // Getters and Setters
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

    public Double getBulkCostPrice() {
        return bulkCostPrice;
    }

    public void setBulkCostPrice(Double bulkCostPrice) {
        this.bulkCostPrice = bulkCostPrice;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public int getQuantityPerBulk() {
        return quantityPerBulk;
    }

    public void setQuantityPerBulk(int quantityPerBulk) {
        this.quantityPerBulk = quantityPerBulk;
    }

    public double getUnitCostPrice() {
        return unitCostPrice;
    }

    public void setUnitCostPrice(double unitCostPrice) {
        this.unitCostPrice = unitCostPrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public double getProfitMargin() {
        return profitMargin;
    }

    public void setProfitMargin(double profitMargin) {
        this.profitMargin = profitMargin;
    }

    public double getTotalProfitRealized() {
        return totalProfitRealized;
    }

    public void setTotalProfitRealized(double totalProfitRealized) {
        this.totalProfitRealized = totalProfitRealized;
    }

    public int getTotalQuantitySold() {
        return totalQuantitySold;
    }

    public void setTotalQuantitySold(int totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }
    public Integer getEstimatedCookingTime() {
        return estimatedCookingTime;
    }

    public void setEstimatedCookingTime(Integer estimatedCookingTime) {
        this.estimatedCookingTime = estimatedCookingTime;
    }
}
