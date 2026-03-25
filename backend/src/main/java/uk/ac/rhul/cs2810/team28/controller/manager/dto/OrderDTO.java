package uk.ac.rhul.cs2810.team28.controller.manager.dto;

import uk.ac.rhul.cs2810.team28.model.order.Order;
import java.time.LocalDateTime;

public class OrderDTO {
    
    private Long id;
    private Integer tableNumber;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
    private Double totalPrice;
    private String waiterName;
    private int itemCount;
    
    public OrderDTO() {}
    
    public OrderDTO(Order order) {
        this.id = order.getId();
        this.tableNumber = order.getTableNumber();
        this.status = order.getOrderStatus() != null ? order.getOrderStatus().name() : null;
        this.createdAt = order.getCreatedAt();
        this.lastUpdated = order.getUpdatedAt();
        this.totalPrice = order.getTotalPrice();
        this.waiterName = order.getUser() != null ? order.getUser().getName() : null;
        this.itemCount = order.getOrderItems() != null ? order.getOrderItems().size() : 0;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public Double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public String getWaiterName() {
        return waiterName;
    }
    
    public void setWaiterName(String waiterName) {
        this.waiterName = waiterName;
    }
    
    public int getItemCount() {
        return itemCount;
    }
    
    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}