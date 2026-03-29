package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

// test class for ManagerDashboardEvent DTO
class ManagerDashboardEventTest {

    // test all setters and getters
    @Test
    void settersAndGetters_workCorrectly() {
        ManagerDashboardEvent event = new ManagerDashboardEvent();

        event.setEventType("ORDER_CREATED");
        event.setMessage("Order created successfully");
        event.setOrderId(10L);
        event.setTableNumber(5);

        assertEquals("ORDER_CREATED", event.getEventType());
        assertEquals("Order created successfully", event.getMessage());
        assertEquals(10L, event.getOrderId());
        assertEquals(5, event.getTableNumber());
    }

    // test constructor with parameters
    @Test
    void constructor_setsValuesCorrectly() {
        ManagerDashboardEvent event =
                new ManagerDashboardEvent("UPDATE", "Updated order", 20L, 3);

        assertEquals("UPDATE", event.getEventType());
        assertEquals("Updated order", event.getMessage());
        assertEquals(20L, event.getOrderId());
        assertEquals(3, event.getTableNumber());
    }

    // test empty constructor
    @Test
    void defaultConstructor_createsEmptyObject() {
        ManagerDashboardEvent event = new ManagerDashboardEvent();

        assertNull(event.getEventType());
        assertNull(event.getMessage());
        assertNull(event.getOrderId());
        assertNull(event.getTableNumber());
    }
}