package uk.ac.rhul.cs2810.team28.service.table;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

/**
 * Handles customer table-session token lifecycle operations.
 *
 * This service issues short-lived signed tokens for table-bound customer sessions
 * and validates incoming session tokens for authenticity, table binding, and expiry.
 */
@Service
public class TableSessionService {

    private static final long SESSION_TTL_MILLIS = 30 * 60 * 1000;

    private final TableRepository tableRepository;
    private final String tableSessionSecret;

    /**
     * Creates a new table session service.
     *
     * @param tableRepository repository used to verify table existence
     */
    @org.springframework.beans.factory.annotation.Autowired
    public TableSessionService(TableRepository tableRepository) {
        this(tableRepository, System.getenv("TABLE_SESSION_SECRET"));
    }

    /**
     * Creates a new table session service with a specific secret (for testing).
     *
     * @param tableRepository  repository used to verify table existence
     * @param configuredSecret String secret to use for signing tokens
     */
    public TableSessionService(TableRepository tableRepository, String configuredSecret) {
        this.tableRepository = tableRepository;
        if (configuredSecret == null || configuredSecret.isBlank()) {
            configuredSecret = UUID.randomUUID().toString();
        }
        this.tableSessionSecret = configuredSecret;
    }

    /**
     * Creates a signed customer session token for a valid table number.
     *
     * @param request request body containing tableNumber
     * @return response containing token metadata or an error response when invalid
     */
    public ResponseEntity<?> createSession(Map<String, Object> request) {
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

    /**
     * Validates a customer table session token.
     * The token must be well-formed, correctly signed, not expired, and match the provided table number.
     *
     * @param request request body containing {@code tableNumber} and {@code token}
     * @return response indicating whether the session is valid
     */
    public ResponseEntity<?> validateSession(Map<String, Object> request) {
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

        if (!valid) return ResponseEntity.status(401).body(Map.of("valid", false));

        return ResponseEntity.ok(Map.of("valid", true, "tableNumber", tokenTableNumber, "expiresAt", expiresAt));
    }

    /**
     * Parses a table number from a request value.
     *
     * @param value raw request value
     * @return parsed table number or {@code null} when not parseable
     */
    private Integer parseTableNumber(Object value) {
        if (value instanceof Number number) return number.intValue();
        
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    /**
     * Signs a session payload using HMAC SHA-256.
     *
     * @param encodedPayload String base64url-encoded token payload
     * @return String base64url-encoded signature
     */
    private String signPayload(String encodedPayload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    tableSessionSecret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
            mac.init(secretKeySpec);
            byte[] signature = mac.doFinal(encodedPayload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign customer table session", ex);
        }
    }
}
