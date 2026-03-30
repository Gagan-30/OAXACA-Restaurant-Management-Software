package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

/**
 * Data Transfer Object (DTO) for dashboard summary statistics.
 */
public class DashboardSummary {

    private int totalTables;
    private int occupiedTables;
    private int availableTables;
    private int activeOrders;
    private int lowStockCount;

    /**
     * Creates a new dashboard summary DTO.
     */
    public DashboardSummary() {
    }

    /**
     * Creates a new dashboard summary DTO with table, order, and low stock data.
     *
     * @param tables        list of table status DTOs
     * @param orders        list of order DTOs
     * @param lowStockItems list of low stock item DTOs
     */
    public DashboardSummary(
            List<TableStatusDTO> tables,
            List<OrderDTO> orders,
            List<LowStockItemDTO> lowStockItems) {
        this.totalTables = tables != null ? tables.size() : 0;
        this.occupiedTables = (int) (tables != null ? tables.stream()
                .filter(t -> !"AVAILABLE".equals(t.getStatus()))
                .count() : 0);
        this.availableTables = this.totalTables - this.occupiedTables;
        this.activeOrders = orders != null ? orders.size() : 0;
        this.lowStockCount = lowStockItems != null ? lowStockItems.size() : 0;
    }

    /**
     * Gets the total number of tables.
     *
     * @return total number of tables
     */
    public int getTotalTables() {
        return totalTables;
    }

    /**
     * Sets the total number of tables.
     *
     * @param totalTables total number of tables
     */
    public void setTotalTables(int totalTables) {
        this.totalTables = totalTables;
    }

    /**
     * Gets the number of occupied tables.
     *
     * @return number of occupied tables
     */
    public int getOccupiedTables() {
        return occupiedTables;
    }

    /**
     * Sets the number of occupied tables.
     *
     * @param occupiedTables number of occupied tables
     */
    public void setOccupiedTables(int occupiedTables) {
        this.occupiedTables = occupiedTables;
    }

    /**
     * Gets the number of available tables.
     *
     * @return number of available tables
     */
    public int getAvailableTables() {
        return availableTables;
    }

    /**
     * Sets the number of available tables.
     *
     * @param availableTables number of available tables
     */
    public void setAvailableTables(int availableTables) {
        this.availableTables = availableTables;
    }

    /**
     * Gets the number of active orders.
     *
     * @return number of active orders
     */
    public int getActiveOrders() {
        return activeOrders;
    }

    /**
     * Sets the number of active orders.
     *
     * @param activeOrders number of active orders
     */
    public void setActiveOrders(int activeOrders) {
        this.activeOrders = activeOrders;
    }

    /**
     * Gets the number of items with low stock.
     *
     * @return number of items with low stock
     */
    public int getLowStockCount() {
        return lowStockCount;
    }

    /**
     * Sets the number of items with low stock.
     *
     * @param lowStockCount number of items with low stock
     */
    public void setLowStockCount(int lowStockCount) {
        this.lowStockCount = lowStockCount;
    }
}
