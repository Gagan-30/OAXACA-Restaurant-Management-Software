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
    

    // Bullet point 5: validate existence and availability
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

}