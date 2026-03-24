package uk.ac.rhul.cs2810.team28.controller.manager.dto;

import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import java.time.LocalDateTime;

public class TableStatusDTO {
    
    private Long id;
    private Integer tableNumber;
    private String status;
    private Long currentOrderId;
    private Integer capacity;
    private String section;
    private Integer currentGuests;
    private String assignedWaiterName;
    private LocalDateTime lastUpdated;
    
    public TableStatusDTO() {}
    
    public TableStatusDTO(RestaurantTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.status = table.getTableStatus() != null ? table.getTableStatus().name() : "AVAILABLE";
        this.currentOrderId = table.getCurrentOrderId();
        this.capacity = table.getCapacity();
        this.section = table.getSection();
        this.currentGuests = table.getCurrentGuests();
        this.assignedWaiterName = table.getAssignedWaiter() != null ? table.getAssignedWaiter().getName() : null;
        this.lastUpdated = table.getLastUpdated();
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
    
    public Long getCurrentOrderId() {
        return currentOrderId;
    }
    
    public void setCurrentOrderId(Long currentOrderId) {
        this.currentOrderId = currentOrderId;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public String getSection() {
        return section;
    }
    
    public void setSection(String section) {
        this.section = section;
    }
    
    public Integer getCurrentGuests() {
        return currentGuests;
    }
    
    public void setCurrentGuests(Integer currentGuests) {
        this.currentGuests = currentGuests;
    }
    
    public String getAssignedWaiterName() {
        return assignedWaiterName;
    }
    
    public void setAssignedWaiterName(String assignedWaiterName) {
        this.assignedWaiterName = assignedWaiterName;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}