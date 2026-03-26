package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

public class DashboardSummary {

    private int totalTables;
    private int occupiedTables;
    private int availableTables;
    private int activeOrders;
    private int pendingServiceRequests;
    private int lowStockCount;

    public DashboardSummary() {
    }

    public DashboardSummary(
            List<TableStatusDTO> tables,
            List<OrderDTO> orders,
            List<ServiceRequestDTO> serviceRequests,
            List<LowStockItemDTO> lowStockItems) {
        this.totalTables = tables != null ? tables.size() : 0;
        this.occupiedTables = (int) (tables != null ? tables.stream()
                .filter(t -> !"AVAILABLE".equals(t.getStatus()))
                .count() : 0);
        this.availableTables = this.totalTables - this.occupiedTables;
        this.activeOrders = orders != null ? orders.size() : 0;
        this.pendingServiceRequests = (int) (serviceRequests != null ? serviceRequests.stream()
                .filter(sr -> "PENDING".equals(sr.getStatus()))
                .count() : 0);
        this.lowStockCount = lowStockItems != null ? lowStockItems.size() : 0;
    }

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
