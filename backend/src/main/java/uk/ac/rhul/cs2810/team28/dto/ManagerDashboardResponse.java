package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

/**
 * Data Transfer Object (DTO) for manager dashboard responses.
 */
public class ManagerDashboardResponse {

    private List<TableStatusDTO> tables;
    private List<OrderDTO> orders;
    private List<LowStockItemDTO> lowStockItems;
    private List<MenuItemDTO> allMenuItems;
    private DashboardSummary summary;

    /**
     * Constructor for creating a new manager dashboard response DTO.
     */
    public ManagerDashboardResponse() {
    }

    /**
     * Creates a new manager dashboard response DTO with tables, orders, low stock
     * items, and menu items.
     *
     * @param tables        list of table statuses
     * @param orders        list of orders
     * @param lowStockItems list of low stock items
     * @param allMenuItems  list of all menu items
     */
    public ManagerDashboardResponse(
            List<TableStatusDTO> tables,
            List<OrderDTO> orders,
            List<LowStockItemDTO> lowStockItems,
            List<MenuItemDTO> allMenuItems) {
        this.tables = tables;
        this.orders = orders;
        this.lowStockItems = lowStockItems;
        this.allMenuItems = allMenuItems;
        this.summary = new DashboardSummary(tables, orders, lowStockItems);
    }

    /**
     * Gets the list of table statuses.
     *
     * @return list of table statuses
     */
    public List<TableStatusDTO> getTables() {
        return tables;
    }

    /**
     * Sets the list of table statuses.
     *
     * @param tables list of table statuses
     */
    public void setTables(List<TableStatusDTO> tables) {
        this.tables = tables;
    }

    /**
     * Gets the list of orders.
     *
     * @return list of orders
     */
    public List<OrderDTO> getOrders() {
        return orders;
    }

    /**
     * Sets the list of orders.
     *
     * @param orders list of orders
     */
    public void setOrders(List<OrderDTO> orders) {
        this.orders = orders;
    }

    /**
     * Gets the list of low stock items.
     *
     * @return list of low stock items
     */
    public List<LowStockItemDTO> getLowStockItems() {
        return lowStockItems;
    }

    /**
     * Sets the list of low stock items.
     *
     * @param lowStockItems list of low stock items
     */
    public void setLowStockItems(List<LowStockItemDTO> lowStockItems) {
        this.lowStockItems = lowStockItems;
    }

    /**
     * Gets the list of all menu items.
     *
     * @return list of all menu items
     */
    public List<MenuItemDTO> getAllMenuItems() {
        return allMenuItems;
    }

    /**
     * Sets the list of all menu items.
     *
     * @param allMenuItems list of all menu items
     */
    public void setAllMenuItems(List<MenuItemDTO> allMenuItems) {
        this.allMenuItems = allMenuItems;
    }

    /**
     * Gets the dashboard summary.
     *
     * @return dashboard summary
     */
    public DashboardSummary getSummary() {
        return summary;
    }

    /**
     * Sets the dashboard summary.
     *
     * @param summary dashboard summary
     */
    public void setSummary(DashboardSummary summary) {
        this.summary = summary;
    }
}