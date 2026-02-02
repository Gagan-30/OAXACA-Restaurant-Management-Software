package uk.ac.rhul.cs2810.team28.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;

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

    /**
     * Constructor for class that controls the creation of grades.
     *
     * @param menuItemRepository A MenuItem object to have operations undergone on.
     */
    public MenuItemController(MenuItemRepository menuItemRepository) {
      this.menuItemRepository = menuItemRepository;
    }

}
