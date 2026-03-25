package uk.ac.rhul.cs2810.team28.repository.inventory;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;

import java.util.List;

public interface InventoryRepository extends CrudRepository<InventoryItem, Long> {
    // Using JPQL query
    @Query("SELECT i FROM InventoryItem i WHERE i.stockLevel <= i.lowStockThreshold")
    List<InventoryItem> findLowStockItems();
    List<InventoryItem> findByCategory(String category);
    InventoryItem findByName(String name);
}