// OrderItemStatusTest.java
package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;

/**
 * Unit tests for OrderItemStatus enum.
 */
class OrderItemStatusTest {

    // Test 1 - Checks that all expected enum constants exist
    @Test
    void enumConstants_allExpectedValuesExist() {
        OrderItemStatus[] statuses = OrderItemStatus.values();

        assertEquals(6, statuses.length);
        assertTrue(containsStatus(statuses, OrderItemStatus.PENDING));
        assertTrue(containsStatus(statuses, OrderItemStatus.IN_PROGRESS));
        assertTrue(containsStatus(statuses, OrderItemStatus.READY));
        assertTrue(containsStatus(statuses, OrderItemStatus.CANCELLED));
        assertTrue(containsStatus(statuses, OrderItemStatus.REDO_REQUESTED));
        assertTrue(containsStatus(statuses, OrderItemStatus.REDONE));
    }

    // Test 2 - Checks that PENDING enum has correct name
    @Test
    void pending_hasCorrectName() {
        assertEquals("PENDING", OrderItemStatus.PENDING.name());
        assertEquals(OrderItemStatus.PENDING, OrderItemStatus.valueOf("PENDING"));
    }

    // Test 3 - Checks that IN_PROGRESS enum has correct name
    @Test
    void inProgress_hasCorrectName() {
        assertEquals("IN_PROGRESS", OrderItemStatus.IN_PROGRESS.name());
        assertEquals(OrderItemStatus.IN_PROGRESS, OrderItemStatus.valueOf("IN_PROGRESS"));
    }

    // Test 4 - Checks that READY enum has correct name
    @Test
    void ready_hasCorrectName() {
        assertEquals("READY", OrderItemStatus.READY.name());
        assertEquals(OrderItemStatus.READY, OrderItemStatus.valueOf("READY"));
    }

    // Test 5 - Checks that CANCELLED enum has correct name
    @Test
    void cancelled_hasCorrectName() {
        assertEquals("CANCELLED", OrderItemStatus.CANCELLED.name());
        assertEquals(OrderItemStatus.CANCELLED, OrderItemStatus.valueOf("CANCELLED"));
    }

    // Test 6 - Checks that REDO_REQUESTED enum has correct name
    @Test
    void redoRequested_hasCorrectName() {
        assertEquals("REDO_REQUESTED", OrderItemStatus.REDO_REQUESTED.name());
        assertEquals(OrderItemStatus.REDO_REQUESTED, OrderItemStatus.valueOf("REDO_REQUESTED"));
    }

    // Test 7 - Checks that REDONE enum has correct name
    @Test
    void redone_hasCorrectName() {
        assertEquals("REDONE", OrderItemStatus.REDONE.name());
        assertEquals(OrderItemStatus.REDONE, OrderItemStatus.valueOf("REDONE"));
    }

    // Helper method to check if a status exists in array
    private boolean containsStatus(OrderItemStatus[] statuses, OrderItemStatus status) {
        for (OrderItemStatus s : statuses) {
            if (s == status) {
                return true;
            }
        }
        return false;
    }
}