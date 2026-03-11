package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.Waiter;
import uk.ac.rhul.cs2810.team28.repository.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableRepository tableRepository;
    private final WaiterRepository waiterRepository;

    public TableController(TableRepository tableRepository, WaiterRepository waiterRepository) {
        this.tableRepository = tableRepository;
        this.waiterRepository = waiterRepository;
    }

    @GetMapping
    public List<RestaurantTable> getAllTables() {
        return (List<RestaurantTable>) tableRepository.findAll();
    }

    @GetMapping("/available")
    public List<RestaurantTable> getAvailableTables() {
        return tableRepository.findByAssignedWaiterIsNull();
    }

    @GetMapping("/waiter/{waiterId}")
    public List<RestaurantTable> getTablesByWaiter(@PathVariable Long waiterId) {
        Waiter waiter = waiterRepository.findById(waiterId)
            .orElseThrow(() -> new IllegalArgumentException("Waiter not found"));
        return tableRepository.findByAssignedWaiter(waiter);
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<RestaurantTable> createTable(@RequestBody RestaurantTable table) {
        table.setCurrentGuests(0);
        table.setOccupied(false);
        RestaurantTable savedTable = tableRepository.save(table);
        return ResponseEntity.ok(savedTable);
    }

    @PutMapping("/{tableId}/assign-waiter")
    public ResponseEntity<RestaurantTable> assignWaiter(
            @PathVariable Long tableId,
            @RequestBody Map<String, Long> request) {
        
        Long waiterId = request.get("waiterId");
        
        RestaurantTable table = tableRepository.findById(tableId)
            .orElseThrow(() -> new IllegalArgumentException("Table not found"));
        
        Waiter waiter = waiterRepository.findById(waiterId)
            .orElseThrow(() -> new IllegalArgumentException("Waiter not found"));
        
        table.setAssignedWaiter(waiter);
        RestaurantTable updatedTable = tableRepository.save(table);
        
        return ResponseEntity.ok(updatedTable);
    }

    @PutMapping("/{tableId}/unassign-waiter")
    public ResponseEntity<RestaurantTable> unassignWaiter(@PathVariable Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
            .orElseThrow(() -> new IllegalArgumentException("Table not found"));
        
        table.setAssignedWaiter(null);
        RestaurantTable updatedTable = tableRepository.save(table);
        
        return ResponseEntity.ok(updatedTable);
    }

    @PutMapping("/{tableId}/occupancy")
    public ResponseEntity<RestaurantTable> updateOccupancy(
            @PathVariable Long tableId,
            @RequestBody Map<String, Object> request) {

        boolean occupied = Boolean.TRUE.equals(request.get("occupied"));
        int currentGuests = 0;
        Object guestsObj = request.get("currentGuests");
        if (guestsObj instanceof Number number) {
            currentGuests = number.intValue();
        }
        currentGuests = Math.max(0, currentGuests);
        
        RestaurantTable table = tableRepository.findById(tableId)
            .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        if (table.getCapacity() != null && table.getCapacity() > 0) {
            currentGuests = Math.min(currentGuests, table.getCapacity());
        }

        table.setOccupied(occupied);
        table.setCurrentGuests(currentGuests);
        RestaurantTable updatedTable = tableRepository.save(table);
        
        return ResponseEntity.ok(updatedTable);
    }
}