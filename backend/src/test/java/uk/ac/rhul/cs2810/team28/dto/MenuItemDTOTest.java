package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

class MenuItemDTOTest {

    @Test
    void testDefaultConstructorAndSettersGetters() {
        MenuItemDTO dto = new MenuItemDTO();

        // Test Setters
        dto.setId(1L);
        dto.setName("Burger");
        dto.setPrice(12.50);
        dto.setBulkCostPrice(50.0);
        dto.setAvailable(true);
        dto.setCategory("MAINS");
        dto.setQuantity(100);
        dto.setLowStockThreshold(10);
        dto.setCostPrice(5.0);
        dto.setQuantityPerBulk(10);
        dto.setUnitCostPrice(5.0);
        dto.setSellingPrice(12.50);
        dto.setProfitMargin(7.50);
        dto.setTotalProfitRealized(750.0);
        dto.setTotalQuantitySold(100);
        dto.setEstimatedCookingTime(15);

        // Test Getters
        assertEquals(1L, dto.getId());
        assertEquals("Burger", dto.getName());
        assertEquals(12.50, dto.getPrice());
        assertEquals(50.0, dto.getBulkCostPrice());
        assertTrue(dto.isAvailable());
        assertEquals("MAINS", dto.getCategory());
        assertEquals(100, dto.getQuantity());
        assertEquals(10, dto.getLowStockThreshold());
        assertEquals(5.0, dto.getCostPrice());
        assertEquals(10, dto.getQuantityPerBulk());
        assertEquals(5.0, dto.getUnitCostPrice());
        assertEquals(12.50, dto.getSellingPrice());
        assertEquals(7.50, dto.getProfitMargin());
        assertEquals(750.0, dto.getTotalProfitRealized());
        assertEquals(100, dto.getTotalQuantitySold());
        assertEquals(15, dto.getEstimatedCookingTime());
    }

    @Test
    void testEntityConstructor_WithCategory_HitsTrueBranch() {
        // Mock the MenuItem entity to strictly control the returned data
        MenuItem mockItem = mock(MenuItem.class);
        when(mockItem.getId()).thenReturn(2L);
        when(mockItem.getName()).thenReturn("Fries");
        when(mockItem.getPrice()).thenReturn(3.50);
        when(mockItem.getBulkCostPrice()).thenReturn(10.0);
        when(mockItem.isAvailable()).thenReturn(false);
        when(mockItem.getQuantity()).thenReturn(50);
        when(mockItem.getLowStockThreshold()).thenReturn(5);
        when(mockItem.getCostPrice()).thenReturn(1.0);
        when(mockItem.getQuantityPerBulk()).thenReturn(10);
        when(mockItem.getUnitCostPrice()).thenReturn(1.0);
        when(mockItem.getSellingPrice()).thenReturn(3.50);
        when(mockItem.getProfitMargin()).thenReturn(2.50);
        when(mockItem.getTotalProfitRealized()).thenReturn(25.0);
        when(mockItem.getTotalQuantitySold()).thenReturn(10);
        when(mockItem.getEstimatedCookingTime()).thenReturn(5);

        // Mock the category to hit the '!= null' branch
        MenuCategory mockCategory = mock(MenuCategory.class);
        when(mockCategory.name()).thenReturn("STARTERS");
        when(mockItem.getCategory()).thenReturn(mockCategory);

        // Instantiate the DTO
        MenuItemDTO dto = new MenuItemDTO(mockItem);

        // Verify mapped correctly
        assertEquals(2L, dto.getId());
        assertEquals("Fries", dto.getName());
        assertEquals("STARTERS", dto.getCategory());
        assertFalse(dto.isAvailable());
        assertEquals(3.50, dto.getPrice());
        assertEquals(10.0, dto.getBulkCostPrice());
        assertEquals(50, dto.getQuantity());
        assertEquals(5, dto.getLowStockThreshold());
        assertEquals(1.0, dto.getCostPrice());
        assertEquals(10, dto.getQuantityPerBulk());
        assertEquals(1.0, dto.getUnitCostPrice());
        assertEquals(3.50, dto.getSellingPrice());
        assertEquals(2.50, dto.getProfitMargin());
        assertEquals(25.0, dto.getTotalProfitRealized());
        assertEquals(10, dto.getTotalQuantitySold());
        assertEquals(5, dto.getEstimatedCookingTime());
    }

    @Test
    void testEntityConstructor_NullCategory_HitsFalseBranch() {
        MenuItem mockItem = mock(MenuItem.class);

        // Return null for category to hit the '== null' branch of the ternary operator
        when(mockItem.getCategory()).thenReturn(null);

        MenuItemDTO dto = new MenuItemDTO(mockItem);

        assertNull(dto.getCategory());
    }
}