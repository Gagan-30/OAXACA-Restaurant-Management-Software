// OrderStatusTest.java
package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;

/**
 * Unit tests for OrderStatus enum.
 */
class OrderStatusTest {

    // Test 1 - Checks that all expected enum constants exist
    @Test
    void enumConstants_allExpectedValuesExist() {
        OrderStatus[] statuses = OrderStatus.values();

        assertEquals(9, statuses.length);
        assertTrue(containsStatus(statuses, OrderStatus.ACCEPT_PENDING));
        assertTrue(containsStatus(statuses, OrderStatus.PENDING));
        assertTrue(containsStatus(statuses, OrderStatus.IN_PROGRESS));
        assertTrue(containsStatus(statuses, OrderStatus.READY));
        assertTrue(containsStatus(statuses, OrderStatus.READY_TO_PAY));
        assertTrue(containsStatus(statuses, OrderStatus.SERVED));
        assertTrue(containsStatus(statuses, OrderStatus.CANCELLED));
        assertTrue(containsStatus(statuses, OrderStatus.REDO_REQUESTED));
        assertTrue(containsStatus(statuses, OrderStatus.REDONE));
    }

    // Test 2 - Checks that ACCEPT_PENDING enum has correct name
    @Test
    void acceptPending_hasCorrectName() {
        assertEquals("ACCEPT_PENDING", OrderStatus.ACCEPT_PENDING.name());
        assertEquals(OrderStatus.ACCEPT_PENDING, OrderStatus.valueOf("ACCEPT_PENDING"));
    }

    // Test 3 - Checks that PENDING enum has correct name
    @Test
    void pending_hasCorrectName() {
        assertEquals("PENDING", OrderStatus.PENDING.name());
        assertEquals(OrderStatus.PENDING, OrderStatus.valueOf("PENDING"));
    }

    // Test 4 - Checks that IN_PROGRESS enum has correct name
    @Test
    void inProgress_hasCorrectName() {
        assertEquals("IN_PROGRESS", OrderStatus.IN_PROGRESS.name());
        assertEquals(OrderStatus.IN_PROGRESS, OrderStatus.valueOf("IN_PROGRESS"));
    }

    // Test 5 - Checks that READY enum has correct name
    @Test
    void ready_hasCorrectName() {
        assertEquals("READY", OrderStatus.READY.name());
        assertEquals(OrderStatus.READY, OrderStatus.valueOf("READY"));
    }

    // Test 6 - Checks that READY_TO_PAY enum has correct name
    @Test
    void readyToPay_hasCorrectName() {
        assertEquals("READY_TO_PAY", OrderStatus.READY_TO_PAY.name());
        assertEquals(OrderStatus.READY_TO_PAY, OrderStatus.valueOf("READY_TO_PAY"));
    }

    // Test 7 - Checks that SERVED enum has correct name
    @Test
    void served_hasCorrectName() {
        assertEquals("SERVED", OrderStatus.SERVED.name());
        assertEquals(OrderStatus.SERVED, OrderStatus.valueOf("SERVED"));
    }

    // Test 8 - Checks that CANCELLED enum has correct name
    @Test
    void cancelled_hasCorrectName() {
        assertEquals("CANCELLED", OrderStatus.CANCELLED.name());
        assertEquals(OrderStatus.CANCELLED, OrderStatus.valueOf("CANCELLED"));
    }

    // Test 9 - Checks that REDO_REQUESTED enum has correct name
    @Test
    void redoRequested_hasCorrectName() {
        assertEquals("REDO_REQUESTED", OrderStatus.REDO_REQUESTED.name());
        assertEquals(OrderStatus.REDO_REQUESTED, OrderStatus.valueOf("REDO_REQUESTED"));
    }

    // Test 10 - Checks that REDONE enum has correct name
    @Test
    void redone_hasCorrectName() {
        assertEquals("REDONE", OrderStatus.REDONE.name());
        assertEquals(OrderStatus.REDONE, OrderStatus.valueOf("REDONE"));
    }

    // Helper method to check if a status exists in array
    private boolean containsStatus(OrderStatus[] statuses, OrderStatus status) {
        for (OrderStatus s : statuses) {
            if (s == status) {
                return true;
            }
        }
        return false;
    }
}