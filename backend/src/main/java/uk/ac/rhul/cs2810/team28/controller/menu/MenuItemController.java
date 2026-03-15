package uk.ac.rhul.cs2810.team28.controller.menu;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.menu.MenuList;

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

    @GetMapping("/image")
    public ResponseEntity<Resource> getImage(@RequestParam("path") String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Path path = Path.of(imagePath).normalize();
            if (!Files.exists(path) || !Files.isRegularFile(path) || !Files.isReadable(path)) {
                return ResponseEntity.notFound().build();
            }

            String detectedType = Files.probeContentType(path);
            MediaType contentType = detectedType != null
                ? MediaType.parseMediaType(detectedType)
                : MediaType.APPLICATION_OCTET_STREAM;

            Resource resource = new FileSystemResource(path);
            return ResponseEntity.ok()
                .contentType(contentType)
                .body(resource);
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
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
                    existing.setPrice(updatedItem.getPrice());
                    existing.setBulkCostPrice(updatedItem.getBulkCostPrice());
                    existing.setQuantityPerBulkPurchase(updatedItem.getQuantityPerBulkPurchase());
                    existing.setAvailable(updatedItem.isAvailable());
                    existing.setCategory(updatedItem.getCategory());
                    existing.setDisplayOrder(updatedItem.getDisplayOrder());
                    existing.setQuantity(updatedItem.getQuantity());
                    existing.setIngredients(updatedItem.getIngredients());
                    existing.setExtraIngredients(updatedItem.getExtraIngredients());
                    existing.setAllergies(updatedItem.getAllergies());
                    existing.setVegetarian(updatedItem.isVegetarian());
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