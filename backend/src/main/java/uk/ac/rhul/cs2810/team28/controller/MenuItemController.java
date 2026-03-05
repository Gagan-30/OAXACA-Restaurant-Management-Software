package uk.ac.rhul.cs2810.team28.controller;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.MenuList;

/**
 * Rest controller for a Menu Item.
 */
@RestController
@RequestMapping("/menuitems")
public class MenuItemController {

    private MenuItemRepository menuItemRepository;
    private MenuList menuList;
    private List<MenuItem> menuItems;
    private final SimpMessagingTemplate messagingTemplate;

    public MenuItemController(MenuItemRepository menuItemRepository, MenuList menuList,
                              SimpMessagingTemplate messagingTemplate) {
        this.menuItemRepository = menuItemRepository;
        this.menuList = menuList;
        this.menuItems = this.menuList.getMenuItems();
        this.messagingTemplate = messagingTemplate;
    }

    private void broadcastMenuItem(MenuItem item) {
        messagingTemplate.convertAndSend("/topic/menuitems", item);
    }


    /**
     * GET /menuitems gets all menu items.
     */
    @GetMapping
    public List<MenuItem> getMenuItems() {
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    /**
     * POST /menuitems saves menu items to the database.
     */
    @PostMapping
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem menuItem) {
        MenuItem savedItem = menuItemRepository.save(menuItem);
        broadcastMenuItem(savedItem);
        return ResponseEntity.ok(savedItem);
    }

    /**
     * PUT /menuitems/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItem updatedItem) {
        return menuItemRepository.findById(id)
                .map(existing -> {
                    existing.setName(updatedItem.getName());
                    existing.setDescription(updatedItem.getDescription());
                    existing.setPrice(updatedItem.getPrice());
                    existing.setAvailable(updatedItem.isAvailable());
                    existing.setCategory(updatedItem.getCategory());
                    existing.setDisplayOrder(updatedItem.getDisplayOrder());
                    existing.setQuantity(updatedItem.getQuantity());
                    existing.setAllergies(updatedItem.getAllergies());
                    existing.setCalories(updatedItem.getCalories());
                    existing.setImageUrl(updatedItem.getImageUrl());

                    MenuItem saved = menuItemRepository.save(existing);
                    broadcastMenuItem(saved);
                    return ResponseEntity.ok(saved);
                }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /menuitems/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        if (!menuItemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        menuItemRepository.deleteById(id);
        messagingTemplate.convertAndSend("/topic/menuitems/deleted", id);
        return ResponseEntity.noContent().build();
    }
}