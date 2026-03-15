package uk.ac.rhul.cs2810.team28.controller.table;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private static final long SESSION_TTL_MILLIS = 30 * 60 * 1000;

    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final String tableSessionSecret;

    public TableController(TableRepository tableRepository, UserRepository userRepository) {
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
        String configuredSecret = System.getenv("TABLE_SESSION_SECRET");
        if (configuredSecret == null || configuredSecret.isBlank()) {
            configuredSecret = UUID.randomUUID().toString();
        }
        this.tableSessionSecret = configuredSecret;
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
        User waiter = userRepository.findById(waiterId)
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

    @PostMapping("/session")
    public ResponseEntity<?> createCustomerTableSession(@RequestBody Map<String, Object> request) {
        Integer tableNumber = parseTableNumber(request.get("tableNumber"));
        if (tableNumber == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "tableNumber is required"));
        }

        if (tableRepository.findByTableNumber(tableNumber).isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Table not found"));
        }

        long issuedAt = Instant.now().toEpochMilli();
        long expiresAt = issuedAt + SESSION_TTL_MILLIS;
        String nonce = UUID.randomUUID().toString();

        String payload = tableNumber + ":" + expiresAt + ":" + nonce;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = signPayload(encodedPayload);
        String token = encodedPayload + "." + signature;

        return ResponseEntity.ok(Map.of(
                "tableNumber", tableNumber,
                "token", token,
                "issuedAt", issuedAt,
                "expiresAt", expiresAt
        ));
    }

    @PostMapping("/session/validate")
    public ResponseEntity<?> validateCustomerTableSession(@RequestBody Map<String, Object> request) {
        Integer requestedTableNumber = parseTableNumber(request.get("tableNumber"));
        String token = request.get("token") == null ? null : request.get("token").toString();

        if (requestedTableNumber == null || token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "error", "tableNumber and token are required"));
        }

        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        String encodedPayload = parts[0];
        String providedSignature = parts[1];
        String expectedSignature = signPayload(encodedPayload);

        if (!MessageDigest.isEqual(providedSignature.getBytes(StandardCharsets.UTF_8),
                expectedSignature.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        String decodedPayload;
        try {
            decodedPayload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        String[] payloadParts = decodedPayload.split(":");
        if (payloadParts.length < 2) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        Integer tokenTableNumber;
        long expiresAt;
        try {
            tokenTableNumber = Integer.parseInt(payloadParts[0]);
            expiresAt = Long.parseLong(payloadParts[1]);
        } catch (NumberFormatException ex) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        boolean tableExists = tableRepository.findByTableNumber(tokenTableNumber).isPresent();
        boolean valid = tableExists
                && tokenTableNumber.equals(requestedTableNumber)
                && expiresAt > Instant.now().toEpochMilli();

        if (!valid) {
            return ResponseEntity.status(401).body(Map.of("valid", false));
        }

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "tableNumber", tokenTableNumber,
                "expiresAt", expiresAt
        ));
    }

    @PutMapping("/{tableId}/assign-waiter")
    public ResponseEntity<RestaurantTable> assignWaiter(
            @PathVariable Long tableId,
            @RequestBody Map<String, Long> request) {
        
        Long waiterId = request.get("waiterId");
        
        RestaurantTable table = tableRepository.findById(tableId)
            .orElseThrow(() -> new IllegalArgumentException("Table not found"));
        
        User waiter = userRepository.findById(waiterId)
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

    private Integer parseTableNumber(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    private String signPayload(String encodedPayload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    tableSessionSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            mac.init(secretKeySpec);
            byte[] signature = mac.doFinal(encodedPayload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign customer table session", ex);
        }
    }
}