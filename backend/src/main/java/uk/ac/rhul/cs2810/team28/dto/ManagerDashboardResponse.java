package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

public class ManagerDashboardResponse {

    private List<TableStatusDTO> tables;
    private List<OrderDTO> orders;
    private List<ServiceRequestDTO> serviceRequests;
    private List<LowStockItemDTO> lowStockItems;
    private List<MenuItemDTO> allMenuItems;
    private DashboardSummary summary;

    public ManagerDashboardResponse() {
    }

    public ManagerDashboardResponse(
            List<TableStatusDTO> tables,
            List<OrderDTO> orders,
            List<ServiceRequestDTO> serviceRequests,
            List<LowStockItemDTO> lowStockItems,
            List<MenuItemDTO> allMenuItems) {
        this.tables = tables;
        this.orders = orders;
        this.serviceRequests = serviceRequests;
        this.lowStockItems = lowStockItems;
        this.allMenuItems = allMenuItems;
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

    public List<MenuItemDTO> getAllMenuItems() {
        return allMenuItems;
    }

    public void setAllMenuItems(List<MenuItemDTO> allMenuItems) {
        this.allMenuItems = allMenuItems;
    }

    public DashboardSummary getSummary() {
        return summary;
    }

    public void setSummary(DashboardSummary summary) {
        this.summary = summary;
    }
}