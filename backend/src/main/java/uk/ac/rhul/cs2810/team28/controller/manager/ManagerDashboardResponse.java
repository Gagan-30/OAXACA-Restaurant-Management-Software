package uk.ac.rhul.cs2810.team28.controller.manager.dto;

import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequest;
import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;

import java.util.List;

public class ManagerDashboardResponse {
    
    private List<TableStatusDTO> tables;
    private List<OrderDTO> orders;
    private List<ServiceRequestDTO> serviceRequests;
    private List<LowStockItemDTO> lowStockItems;
    private DashboardSummary summary;
    
    public ManagerDashboardResponse() {}
    
    public ManagerDashboardResponse(
            List<TableStatusDTO> tables,
            List<OrderDTO> orders,
            List<ServiceRequestDTO> serviceRequests,
            List<LowStockItemDTO> lowStockItems) {
        this.tables = tables;
        this.orders = orders;
        this.serviceRequests = serviceRequests;
        this.lowStockItems = lowStockItems;
        this.summary = new DashboardSummary(tables, orders, serviceRequests, lowStockItems);
    }
    
    // Getters and setters
    public List<TableStatusDTO> getTables() {
        return tables;
    }
    
    public void setTables(List<TableStatusDTO> tables) {
        this.tables = tables;
    }
    
    public List<OrderDTO> getOrders() {
        return orders;
    }
    
    public void setOrders(List<OrderDTO> orders) {
        this.orders = orders;
    }
    
    public List<ServiceRequestDTO> getServiceRequests() {
        return serviceRequests;
    }
    
    public void setServiceRequests(List<ServiceRequestDTO> serviceRequests) {
        this.serviceRequests = serviceRequests;
    }
    
    public List<LowStockItemDTO> getLowStockItems() {
        return lowStockItems;
    }
    
    public void setLowStockItems(List<LowStockItemDTO> lowStockItems) {
        this.lowStockItems = lowStockItems;
    }
    
    public DashboardSummary getSummary() {
        return summary;
    }
    
    public void setSummary(DashboardSummary summary) {
        this.summary = summary;
    }
    
    // Inner class for statistical summary
    public static class DashboardSummary {
        private int totalTables;
        private int occupiedTables;
        private int availableTables;
        private int activeOrders;
        private int pendingServiceRequests;
        private int lowStockCount;
        
        public DashboardSummary(
                List<TableStatusDTO> tables,
                List<OrderDTO> orders,
                List<ServiceRequestDTO> serviceRequests,
                List<LowStockItemDTO> lowStockItems) {
            
            this.totalTables = tables != null ? tables.size() : 0;
            this.occupiedTables = (int) (tables != null ? tables.stream()
                    .filter(t -> t.getStatus() != RestaurantTable.TableStatus.AVAILABLE)
                    .count() : 0);
            this.availableTables = this.totalTables - this.occupiedTables;
            this.activeOrders = orders != null ? orders.size() : 0;
            this.pendingServiceRequests = (int) (serviceRequests != null ? serviceRequests.stream()
                    .filter(sr -> "PENDING".equals(sr.getStatus()))
                    .count() : 0);
            this.lowStockCount = lowStockItems != null ? lowStockItems.size() : 0;
        }
        
        // Getters and setters
        public int getTotalTables() {
            return totalTables;
        }
        
        public void setTotalTables(int totalTables) {
            this.totalTables = totalTables;
        }
        
        public int getOccupiedTables() {
            return occupiedTables;
        }
        
        public void setOccupiedTables(int occupiedTables) {
            this.occupiedTables = occupiedTables;
        }
        
        public int getAvailableTables() {
            return availableTables;
        }
        
        public void setAvailableTables(int availableTables) {
            this.availableTables = availableTables;
        }
        
        public int getActiveOrders() {
            return activeOrders;
        }
        
        public void setActiveOrders(int activeOrders) {
            this.activeOrders = activeOrders;
        }
        
        public int getPendingServiceRequests() {
            return pendingServiceRequests;
        }
        
        public void setPendingServiceRequests(int pendingServiceRequests) {
            this.pendingServiceRequests = pendingServiceRequests;
        }
        
        public int getLowStockCount() {
            return lowStockCount;
        }
        
        public void setLowStockCount(int lowStockCount) {
            this.lowStockCount = lowStockCount;
        }
    }
}