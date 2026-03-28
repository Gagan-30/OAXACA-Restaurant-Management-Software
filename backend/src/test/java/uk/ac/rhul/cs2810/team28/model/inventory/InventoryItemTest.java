package uk.ac.rhul.cs2810.team28.model.inventory;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class InventoryItemTest {

    @Test
    void testDefaultConstructor() {
        InventoryItem item = new InventoryItem();

        // The default constructor should automatically set lastUpdated
        assertNotNull(item.getLastUpdated());
    }

    @Test
    void testParameterizedConstructor() {
        InventoryItem item = new InventoryItem("Tomatoes", 50, 10, "kg");

        assertEquals("Tomatoes", item.getName());
        assertEquals(50, item.getStockLevel());
        assertEquals(10, item.getLowStockThreshold());
        assertEquals("kg", item.getUnit());

        // Ensure lastUpdated was automatically set
        assertNotNull(item.getLastUpdated());
    }

    @Test
    void testStandardGettersAndSetters() {
        InventoryItem item = new InventoryItem();

        item.setId(1L);
        item.setName("Flour");
        item.setLowStockThreshold(5);
        item.setUnit("bags");
        item.setCategory("Dry Goods");
        item.setSupplier("Baking Co");
        item.setReorderQuantity(20);

        LocalDateTime customTime = LocalDateTime.of(2023, 1, 1, 12, 0);
        item.setLastUpdated(customTime);

        assertEquals(1L, item.getId());
        assertEquals("Flour", item.getName());
        assertEquals(5, item.getLowStockThreshold());
        assertEquals("bags", item.getUnit());
        assertEquals("Dry Goods", item.getCategory());
        assertEquals("Baking Co", item.getSupplier());
        assertEquals(20, item.getReorderQuantity());
        assertEquals(customTime, item.getLastUpdated());
    }

    // ==========================================
    // CUSTOM LOGIC TESTS
    // ==========================================

    @Test
    void testSetStockLevel_UpdatesLastUpdatedTimestamp() throws InterruptedException {
        InventoryItem item = new InventoryItem();
        LocalDateTime originalTime = item.getLastUpdated();

        // Tiny sleep to ensure the clock ticks forward so the new timestamp is strictly greater
        Thread.sleep(10);

        item.setStockLevel(100);

        assertEquals(100, item.getStockLevel());
        assertNotNull(item.getLastUpdated());
        assertTrue(item.getLastUpdated().isAfter(originalTime), "lastUpdated should be updated when stock level changes");
    }

    // ==========================================
    // IS LOW STOCK BRANCH TESTS
    // ==========================================

    @Test
    void isLowStock_StockBelowThreshold_ReturnsTrue() {
        InventoryItem item = new InventoryItem("Milk", 2, 5, "liters");
        assertTrue(item.isLowStock());
    }

    @Test
    void isLowStock_StockExactlyAtThreshold_ReturnsTrue() {
        InventoryItem item = new InventoryItem("Milk", 5, 5, "liters");
        assertTrue(item.isLowStock());
    }

    @Test
    void isLowStock_StockAboveThreshold_ReturnsFalse() {
        InventoryItem item = new InventoryItem("Milk", 10, 5, "liters");
        assertFalse(item.isLowStock());
    }
}