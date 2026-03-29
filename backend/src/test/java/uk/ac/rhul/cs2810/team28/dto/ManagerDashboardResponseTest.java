package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

// test class for ManagerDashboardResponse DTO
class ManagerDashboardResponseTest {

    // test all setters and getters
    @Test
    void settersAndGetters_workCorrectly() {
        ManagerDashboardResponse response = new ManagerDashboardResponse();

        List<TableStatusDTO> tables = List.of();
        List<OrderDTO> orders = List.of();
        List<ServiceRequestDTO> requests = List.of();
        List<LowStockItemDTO> stock = List.of();
        List<MenuItemDTO> menu = List.of();
        DashboardSummary summary = new DashboardSummary();

        response.setTables(tables);
        response.setOrders(orders);
        response.setServiceRequests(requests);
        response.setLowStockItems(stock);
        response.setAllMenuItems(menu);
        response.setSummary(summary);

        assertEquals(tables, response.getTables());
        assertEquals(orders, response.getOrders());
        assertEquals(requests, response.getServiceRequests());
        assertEquals(stock, response.getLowStockItems());
        assertEquals(menu, response.getAllMenuItems());
        assertEquals(summary, response.getSummary());
    }

    // test parameterised constructor
    @Test
    void constructor_setsValuesCorrectly() {
        List<TableStatusDTO> tables = List.of();
        List<OrderDTO> orders = List.of();
        List<ServiceRequestDTO> requests = List.of();
        List<LowStockItemDTO> stock = List.of();
        List<MenuItemDTO> menu = List.of();

        ManagerDashboardResponse response =
                new ManagerDashboardResponse(tables, orders, requests, stock, menu);

        assertEquals(tables, response.getTables());
        assertEquals(orders, response.getOrders());
        assertEquals(requests, response.getServiceRequests());
        assertEquals(stock, response.getLowStockItems());
        assertEquals(menu, response.getAllMenuItems());

        // summary should be auto-created
        assertNotNull(response.getSummary());
    }

    // test default constructor
    @Test
    void defaultConstructor_createsEmptyObject() {
        ManagerDashboardResponse response = new ManagerDashboardResponse();

        assertNull(response.getTables());
        assertNull(response.getOrders());
        assertNull(response.getServiceRequests());
        assertNull(response.getLowStockItems());
        assertNull(response.getAllMenuItems());
        assertNull(response.getSummary());
    }
}