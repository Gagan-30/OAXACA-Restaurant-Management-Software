package uk.ac.rhul.cs2810.team28.controller.table;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.table.TableSessionService;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

import java.util.List;
import java.util.Map;

/**
 * Exposes table management and customer table-session endpoints.
 */
@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final TableSessionService tableSessionService;
    private final NotificationService notificationService;

    /**
     * Creates a new table controller.
     *
     * @param tableRepository     repository for table operations
     * @param userRepository      repository for waiter lookup
     * @param tableSessionService service for table session token operations
     * @param notificationService service for sending notifications
     */
    public TableController(TableRepository tableRepository, UserRepository userRepository,
            TableSessionService tableSessionService, NotificationService notificationService) {
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
        this.tableSessionService = tableSessionService;
        this.notificationService = notificationService;
    }

    /**
     * GET /tables
     * 
     * Retrieves all tables.
     *
     * @return list of tables
     */
    @GetMapping
    public List<RestaurantTable> getAllTables() {
        return (List<RestaurantTable>) tableRepository.findAll();
    }

    /**
     * GET /tables/available
     * 
     * Retrieves all tables without an assigned waiter.
     *
     * @return list of available tables
     */
    @GetMapping("/available")
    public List<RestaurantTable> getAvailableTables() {
        return tableRepository.findByAssignedWaiterIsNull();
    }

    /**
     * GET /tables/waiter/{waiterId}
     * 
     * Retrieves all tables assigned to a specific waiter.
     *
     * @param waiterId Long waiter identifier
     * @return list of waiter-assigned tables
     */
    @GetMapping("/waiter/{waiterId}")
    public List<RestaurantTable> getTablesByWaiter(@PathVariable Long waiterId) {
        User waiter = userRepository.findById(waiterId)
                .orElseThrow(() -> new IllegalArgumentException("Waiter not found"));
        return tableRepository.findByAssignedWaiter(waiter);
    }

    /**
     * POST /tables
     * 
     * Allows Manager or Admin to create new table.
     *
     * @param table RestaurantTable details
     * @return Response Entitiy containing the created table
     */
    @PostMapping
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantTable> createTable(@RequestBody RestaurantTable table) {
        table.setCurrentGuests(0);
        table.setOccupied(false);
        RestaurantTable savedTable = tableRepository.save(table);
        return ResponseEntity.ok(savedTable);
    }

    /**
     * PUT /tables/{id}
     * 
     * Allows Manager or Admin to update an existing table (e.g., capacity, table number).
     *
     * @param id Long table identifier
     * @param updatedTable the updated table data
     * @return ResponseEntity containing the updated table
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantTable> updateTable(@PathVariable Long id,
            @RequestBody RestaurantTable updatedTable) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        if (updatedTable.getTableNumber() != null) {
            table.setTableNumber(updatedTable.getTableNumber());
        }
        if (updatedTable.getCapacity() != null) {
            table.setCapacity(updatedTable.getCapacity());
        }
        if (updatedTable.getSection() != null) {
            table.setSection(updatedTable.getSection());
        }

        return ResponseEntity.ok(tableRepository.save(table));
    }

    /**
     * DELETE /tables/{id}
     * 
     * Allows Manager or Admin to delete a table.
     *
     * @param id Long table identifier
     * @return ResponseEntity confirming deletion or 404 if table not found.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        if (!tableRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        tableRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /tables/session
     * 
     * Creates a customer table session token.
     *
     * @param request request containing table number
     * @return session token payload or validation error
     */
    @PostMapping("/session")
    public ResponseEntity<?> createCustomerTableSession(@RequestBody Map<String, Object> request) {
        return tableSessionService.createSession(request);
    }

    /**
     * POST /tables/session/validate
     * 
     * Validates a customer table session token.
     *
     * @param request request containing table number and token
     * @return validation result
     */
    @PostMapping("/session/validate")
    public ResponseEntity<?> validateCustomerTableSession(@RequestBody Map<String, Object> request) {
        return tableSessionService.validateSession(request);
    }

    /**
     * PUT /tables/{tableId}/assign-waiter
     * 
     * Assigns a waiter to a table.
     *
     * @param tableId Long table identifier
     * @param request request containing waiterId
     * @return updated table
     */
    @PutMapping("/{tableId}/assign-waiter")
    public ResponseEntity<RestaurantTable> assignWaiter(@PathVariable Long tableId,
            @RequestBody Map<String, Long> request) {
        Long waiterId = request.get("waiterId");

        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        User waiter = userRepository.findById(waiterId)
                .orElseThrow(() -> new IllegalArgumentException("Waiter not found"));

        table.setAssignedWaiter(waiter);
        RestaurantTable updatedTable = tableRepository.save(table);
        notificationService.notifyTableStatusChanged(
                updatedTable.getTableNumber(),
                "Waiter assigned to table " + updatedTable.getTableNumber());

        return ResponseEntity.ok(updatedTable);
    }

    /**
     * PUT /tables/{tableId}/unassign-waiter
     * 
     * Removes waiter assignment from a table.
     *
     * @param tableId Long table identifier
     * @return updated table
     */
    @PutMapping("/{tableId}/unassign-waiter")
    public ResponseEntity<RestaurantTable> unassignWaiter(@PathVariable Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        table.setAssignedWaiter(null);
        RestaurantTable updatedTable = tableRepository.save(table);

        notificationService.notifyTableStatusChanged(
                updatedTable.getTableNumber(),
                "Waiter unassigned from table " + updatedTable.getTableNumber());

        return ResponseEntity.ok(updatedTable);
    }

    /**
     * PUT /tables/{tableId}/occupancy
     * 
     * Updates occupancy and current guest count for a table.
     *
     * @param tableId Long table identifier
     * @param request request containing occupancy fields
     * @return updated table
     */
    @PutMapping("/{tableId}/occupancy")
    public ResponseEntity<RestaurantTable> updateOccupancy(@PathVariable Long tableId,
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

        notificationService.notifyTableStatusChanged(
                updatedTable.getTableNumber(),
                "Table " + updatedTable.getTableNumber() + " updated");

        return ResponseEntity.ok(updatedTable);
    }
}