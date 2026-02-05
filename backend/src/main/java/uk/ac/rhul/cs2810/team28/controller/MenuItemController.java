package uk.ac.rhul.cs2810.team28.controller;

import java.util.List;
import java.util.Map;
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
import uk.ac.rhul.cs2810.team28.MenuItem;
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

    @GetMapping("/menuitems")
    public List<MenuItem> getMenuItems() {
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    @PostMapping("/menuitems")
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem menuItem) {
        MenuItem savedItem = menuItemRepository.save(menuItem);
        return ResponseEntity.ok(savedItem);
    }

    @PutMapping("/menuitems/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItem updatedItem) {

        return menuItemRepository.findById(id).map(existingItem -> {
            existingItem.setName(updatedItem.getName());
            existingItem.setPrice(updatedItem.getPrice());
            existingItem.setAvailable(updatedItem.isAvailable());
            existingItem.setDescription(updatedItem.getDescription());
            existingItem.setAllergies(updatedItem.getAllergies());
            existingItem.setAllergens(updatedItem.getAllergiesList());

            MenuItem savedItem = menuItemRepository.save(existingItem);
            return ResponseEntity.ok(savedItem);
        }).orElse(ResponseEntity.notFound().build());
    }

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

    @DeleteMapping("/menuitems/{id}")
    public String removeItem(@PathVariable long id) {
        menuItems.removeIf(menuItem -> menuItem.getId() == id);
        return "Menu Item removed from Menu";
    }
}