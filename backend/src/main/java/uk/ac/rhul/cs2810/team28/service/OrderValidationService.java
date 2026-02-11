package uk.ac.rhul.cs2810.team28.service;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;

@Service
public class OrderValidationService {

    private final MenuItemRepository menuItemRepository;

    public OrderValidationService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }
    
    // Bullet point 6: validate quantity
    public void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }
    
    // Bullet point 5: validate existence and asvailability
    public MenuItem validateMenuItem(Long menuItemId) {

        if (menuItemId == null) {
            throw new IllegalArgumentException("Menu item id cannot be null");
        }

        MenuItem item = menuItemRepository.findById(menuItemId).orElse(null);

        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + menuItemId);
        }

        // Uses your isInStock() method (best choice)
        if (!item.isInStock()) {
            throw new IllegalArgumentException("Menu item is out of stock or unavailable: " + menuItemId);
        }

        return item;
    }
    
    // Optional helper method for POST endpoint
    public MenuItem validateOrderItem(Long menuItemId, int quantity) {
        validateQuantity(quantity);
        return validateMenuItem(menuItemId);
    }
}