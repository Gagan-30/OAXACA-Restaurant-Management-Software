package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.order.OrderValidationService;

/**
 * Basic unit tests for OrderValidationService.
 */
public class OrderValidationServiceTest {
	
	private MenuItemRepository menuItemRepository;
	private OrderValidationService orderValidationService;

	@BeforeEach
	void setUp() {
		menuItemRepository = mock(MenuItemRepository.class);
		orderValidationService = new OrderValidationService(menuItemRepository);
	}

	/**
	 * Test 1 - valid quantity should not throw exception.
	 */
	@Test
	void validateQuantity_valid_doesNotThrow() {
		assertDoesNotThrow(() -> {
			orderValidationService.validateQuantity(2);
		});
	}

	/**
	 * Test 2 - zero quantity should throw exception.
	 */
	@Test
	void validateQuantity_zero_throwsException() {
		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateQuantity(0);
		});
	}

	/**
	 * Test 3 - negative quantity should throw exception.
	 */
	@Test
	void validateQuantity_negative_throwsException() {
		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateQuantity(-3);
		});
	}

	/**
	 * Test 4 - null menu item id should throw exception.
	 */
	@Test
	void validateMenuItem_nullId_throwsException() {
		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateMenuItem(null);
		});
	}

	/**
	 * Test 5 - missing menu item should throw exception.
	 */
	@Test
	void validateMenuItem_notFound_throwsException() {
		when(menuItemRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateMenuItem(1L);
		});
	}

	/**
	 * Test 6 - unavailable menu item should throw exception.
	 */
	@Test
	void validateMenuItem_outOfStock_throwsException() {
		MenuItem menuItem = new MenuItem("Burger", 8.0, MenuCategory.MAIN_COURSE);
		menuItem.setAvailable(false);

		when(menuItemRepository.findById(2L)).thenReturn(Optional.of(menuItem));

		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateMenuItem(2L);
		});
	}

	/**
	 * Test 7 - valid available menu item should be returned.
	 */
	@Test
	void validateMenuItem_valid_returnsMenuItem() {
		MenuItem menuItem = new MenuItem("Pizza", 10.0, MenuCategory.MAIN_COURSE);
		menuItem.setAvailable(true);
		menuItem.setQuantity(10);

		when(menuItemRepository.findById(3L)).thenReturn(Optional.of(menuItem));

		MenuItem result = orderValidationService.validateMenuItem(3L);

		assertSame(menuItem, result);
	}

	/**
	 * Test 8 - validateOrderItem should return menu item when both values are valid.
	 */
	@Test
	void validateOrderItem_valid_returnsMenuItem() {
		MenuItem menuItem = new MenuItem("Pasta", 12.0, MenuCategory.MAIN_COURSE);
		menuItem.setAvailable(true);
		menuItem.setQuantity(10);

		when(menuItemRepository.findById(4L)).thenReturn(Optional.of(menuItem));

		MenuItem result = orderValidationService.validateOrderItem(4L, 2);

		assertSame(menuItem, result);
	}

	/**
	 * Test 9 - validateOrderItem should throw exception for bad quantity.
	 */
	@Test
	void validateOrderItem_badQuantity_throwsException() {
		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateOrderItem(4L, 0);
		});
	}

	/**
	 * Test 10 - validateOrderItem should throw exception for missing menu item.
	 */
	@Test
	void validateOrderItem_missingItem_throwsException() {
		when(menuItemRepository.findById(5L)).thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateOrderItem(5L, 2);
		});
	}

	/**
	 * Test 11 - validateOrderItem should throw exception when requested quantity exceeds available stock.
	 */
	@Test
	void validateOrderItem_insufficientStock_throwsException() {
		MenuItem menuItem = new MenuItem("Pasta", 12.0, MenuCategory.MAIN_COURSE);
		menuItem.setAvailable(true);
		menuItem.setQuantity(5); // Only 5 in stock

		when(menuItemRepository.findById(6L)).thenReturn(Optional.of(menuItem));

		// Requesting 10
		assertThrows(IllegalArgumentException.class, () -> {
			orderValidationService.validateOrderItem(6L, 10);
		});
	}

	/**
	 * Test 12 - validateOrderItem should pass when quantity is null (not tracked).
	 */
	@Test
	void validateOrderItem_nullQuantity_doesNotThrow() {
		MenuItem menuItem = new MenuItem("Pasta", 12.0, MenuCategory.MAIN_COURSE);
		menuItem.setAvailable(true);
		menuItem.setQuantity(null); // No tracking

		when(menuItemRepository.findById(7L)).thenReturn(Optional.of(menuItem));

		assertDoesNotThrow(() -> {
			orderValidationService.validateOrderItem(7L, 100);
		});
	}
}
