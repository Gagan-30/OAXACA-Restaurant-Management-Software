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
import uk.ac.rhul.cs2810.team28.service.manager.PricingService;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

/**
 * Rest controller for a Menu Item.
 */
@RestController
@RequestMapping("/menuitems")
public class MenuItemController {

    private MenuItemRepository menuItemRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final PricingService pricingService;
    private final NotificationService notificationService;

    
    public MenuItemController(MenuItemRepository menuItemRepository, SimpMessagingTemplate messagingTemplate,
            PricingService pricingService, NotificationService notificationService) {
    	this.menuItemRepository = menuItemRepository;
    	this.messagingTemplate = messagingTemplate;
    	this.pricingService = pricingService;
    	this.notificationService = notificationService;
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
    public ResponseEntity<?> addMenuItem(@RequestBody MenuItem menuItem) {
        try {
            pricingService.validatePricingInputs(menuItem.getCostPrice(), menuItem.getQuantityPerBulk(), menuItem.getSellingPrice());
            double unitCost = pricingService.calculateUnitCost(menuItem.getCostPrice(), menuItem.getQuantityPerBulk());
            menuItem.setUnitCostPrice(unitCost);
            pricingService.validateMinimumMargin(unitCost, menuItem.getSellingPrice());
            double margin = pricingService.calculateProfitMargin(unitCost, menuItem.getSellingPrice());
            menuItem.setProfitMargin(margin);
            menuItem.setPrice(menuItem.getSellingPrice());
            
            if (menuItem.getQuantity() != null && menuItem.getQuantity() <= 0) {
                menuItem.setAvailable(false);
            }
            
            MenuItem savedItem = menuItemRepository.save(menuItem);
            broadcastMenuItem(savedItem);
            
            notificationService.notifyStockLevelUpdated(
            	    "New item added: " + savedItem.getName()
            );

            return ResponseEntity.ok(savedItem);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * PUT /menuitems/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMenuItem(@PathVariable Long id, @RequestBody MenuItem updatedItem) {
        return menuItemRepository.findById(id)
                .<ResponseEntity<?>>map(existing -> {
                    try {
                        pricingService.validatePricingInputs(updatedItem.getCostPrice(), updatedItem.getQuantityPerBulk(), updatedItem.getSellingPrice());
                        existing.setCostPrice(updatedItem.getCostPrice());
                        existing.setQuantityPerBulk(updatedItem.getQuantityPerBulk());
                        existing.setSellingPrice(existing.getSellingPrice());

                        double unitCost = pricingService.calculateUnitCost(existing.getCostPrice(), existing.getQuantityPerBulk());
                        existing.setUnitCostPrice(unitCost);

                        pricingService.validateMinimumMargin(unitCost, existing.getSellingPrice());
                        double margin = pricingService.calculateProfitMargin(unitCost, existing.getSellingPrice());
                        existing.setProfitMargin(margin);

                        existing.setPrice(existing.getSellingPrice());
                        existing.setName(updatedItem.getName());
                        existing.setQuantity(updatedItem.getQuantity());
                        if (existing.getQuantity() != null && existing.getQuantity() <= 0) {
                            existing.setAvailable(false);
                        } else {
                            existing.setAvailable(updatedItem.isAvailable());
                        }
                        existing.setLowStockThreshold(updatedItem.getLowStockThreshold());
                        existing.setIngredients(updatedItem.getIngredients());
                        existing.setExtraIngredients(updatedItem.getExtraIngredients());
                        existing.setAllergies(updatedItem.getAllergies());
                        existing.setVegetarian(updatedItem.isVegetarian());
                        existing.setHalal(updatedItem.isHalal());
                        existing.setGlutenFree(updatedItem.isGlutenFree());
                        existing.setDairyFree(updatedItem.isDairyFree());
                        existing.setCalories(updatedItem.getCalories());
                        existing.setImageUrl(updatedItem.getImageUrl());
                        existing.setEstimatedCookingTime(updatedItem.getEstimatedCookingTime());

                        MenuItem saved = menuItemRepository.save(existing);
                        broadcastMenuItem(saved);
                        
                        notificationService.notifyStockLevelUpdated(
                        	    "Item updated: " + saved.getName()
                        );
                        
                        return ResponseEntity.ok(saved);
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest().body(e.getMessage());
                    }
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
        
        notificationService.notifyStockLevelUpdated(
        	    "Item deleted with ID: " + id
        );
        
        return ResponseEntity.noContent().build();
    }
}