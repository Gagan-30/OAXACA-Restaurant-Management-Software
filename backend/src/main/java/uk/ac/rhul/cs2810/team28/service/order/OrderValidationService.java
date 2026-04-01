package uk.ac.rhul.cs2810.team28.service.order;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;

/**
 * Service class responsible for validating order input before an order is
 * created.
 */
@Service
public class OrderValidationService {

    private final MenuItemRepository menuItemRepository;

    /**
     * Constructor for OrderValidationService.
     * 
     * @param menuItemRepository the menu item repository
     */
    public OrderValidationService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    /**
     * Checks that quantity provided is valid and is greater than zero.
     * 
     * @param quantity Int quantity to validate
     */
    public void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }

    /**
     * Checks that the menu items exists and available to order.
     *
     * @param menuItemId Long id of menu item being ordered
     * @return the valid MenuItem object if all checks pass
     */
    public MenuItem validateMenuItem(Long menuItemId) {

        if (menuItemId == null) {
            throw new IllegalArgumentException("Menu item id cannot be null");
        }

        MenuItem item = menuItemRepository.findById(menuItemId).orElse(null);

        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + menuItemId);
        }

        // Using isInStock method which checks 'available' flag and quantity > 0
        if (!item.isInStock()) {
            throw new IllegalArgumentException("Menu item is out of stock: " + item.getName());
        }

        return item;
    }

    /**
     * Validates both quantity and menu item.
     * 
     * @param menuItemId        Long id of menu item being ordered
     * @param requestedQuantity Int quantity being ordered
     * @return the valid MenuItem object if all checks pass
     */
    public MenuItem validateOrderItem(Long menuItemId, int requestedQuantity) {
        validateQuantity(requestedQuantity);
        MenuItem item = validateMenuItem(menuItemId);

        // If it's a menu item with tracked quantity, check if enough is available
        if (item.getQuantity() != null && item.getQuantity() < requestedQuantity) {
            throw new IllegalArgumentException("Not enough stock for " + item.getName() +
                    ". Available: " + item.getQuantity() + ", Requested: " + requestedQuantity);
        }

        return item;
    }
}