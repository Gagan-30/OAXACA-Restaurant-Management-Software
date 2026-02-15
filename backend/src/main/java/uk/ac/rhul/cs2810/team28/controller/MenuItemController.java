package uk.ac.rhul.cs2810.team28.controller;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.MenuList;

/**
 * Rest controller for a Menu Item.
 */
@RestController
/*
 * Class for controlling Menu Items on database. Contains methods to add items to the menu, remove
 * items, update items and reorder menu list.
 */

public class MenuItemController {
    private MenuItemRepository menuItemRepository;
    private MenuList menuList;
    private List<MenuItem> menuItems;

    /**
     * Constructor for class that controls the creation of grades.
     *
     * @param menuItemRepository A MenuItem object to have operations undergone on.
     * @param menuList           a menu containing menu items.
     */
    public MenuItemController(MenuItemRepository menuItemRepository, MenuList menuList) {
        this.menuItemRepository = menuItemRepository;
        this.menuList = menuList;
        this.menuItems = this.menuList.getMenuItems();
    }

    /**
     * GET /menuitems gets all menu items.
     * 
     * @return list of all menu items.
     */
    @GetMapping("/menuitems")
    public List<MenuItem> getMenuItems() {
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    /**
     * POST /menuitems saves menu items to the database.
     * 
     * adds menu item to the menuItemRepository database.
     */
    @PostMapping("/menuitems")
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem menuItem) {
        MenuItem savedItem = menuItemRepository.save(menuItem);
        return ResponseEntity.ok(savedItem);
    }

    /**
     * PUT /menuitems/{id}.
     * 
     * @param id : the id of the menu item to be updated.
     * @param updatedItem : the item to replace the existing item.
     * @return saves item to the database.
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
                    existing.setIngredients(updatedItem.getIngredients());
                    existing.setAllergies(updatedItem.getAllergies());

                    MenuItem saved = menuItemRepository.save(existing);
                    return ResponseEntity.ok(saved);

                }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /menuitems/reorder reorders menu items on the menu.
     * 
     * @param orderedIds a list of ids in the new order that is required.
     * @return the reordered menu as a list of menu items.
     */
    // To Add Later, Reorder will be done next sprint as not needed yet.
    @PutMapping("/menuitems/reorder")
    public ResponseEntity<List<MenuItem>> reorderMenuItems(@RequestBody List<Long> orderedIds) {
        if (orderedIds.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        var itemById = menuItems.stream().collect(Collectors.toMap(MenuItem::getId, item -> item));

        List<MenuItem> reordered = orderedIds.stream().map(id -> itemById.get(id)).filter(item -> item != null).collect(Collectors.toList());

        menuItems.clear();
        menuItems.addAll(reordered);

        return ResponseEntity.ok(menuItems);
    }

    /**
     * DELETE /menuitems/{id}.
     * 
     * @param id the id of the menu item to be deleted from the repository.
     * @return a message to show the succesful deletion.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        if (!menuItemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        menuItemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}