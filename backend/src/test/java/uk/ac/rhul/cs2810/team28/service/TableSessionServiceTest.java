package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.table.TableSessionService;

/**
 * Test class for TableServiceService.
 */
@SuppressWarnings("unchecked")
public class TableSessionServiceTest {
  private TableRepository tableRepository;
  private TableSessionService tableSessionService;
  private RestaurantTable testTable;

  @BeforeEach
  void setUp() {
    tableRepository = mock(TableRepository.class);
    tableSessionService = new TableSessionService(tableRepository);

    testTable = new RestaurantTable();
    testTable.setId(1L);
    testTable.setTableNumber(2);
  }

  // Test 1 - return token when valid table has correct fields
  @Test
  void test_validTable() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 2);

    when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertEquals(2, body.get("tableNumber"));
    assertNotNull(body.get("token"));
    assertNotNull(body.get("issuedAt"));
    assertNotNull(body.get("expiresAt"));
  }

  // test 2 - BAD_REQUEST when tableNumber is missing
  @Test
  void test_missingTableNumber_badRequest() {
    Map<String, Object> request = new HashMap<>();

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertEquals("tableNumber is required", body.get("error"));
  }

  // test 3 - BAD_REQUEST when tableNumber is null
  @Test
  void test_nullTableNumber_badRequest() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", null);

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 4- returns 401 when table doesn't exist
  @Test
  void test_tableNotFound() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 2354);

    when(tableRepository.findByTableNumber(2354)).thenReturn(Optional.empty());

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertEquals("Table not found", body.get("error"));
  }

  // test 5 tablenumber is a string but number
  @Test
  void testTableNumberString() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", "2");

    when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertEquals(2, body.get("tableNumber"));

  }

  // test 6 - BAD_REQUEST when tableNumber is invalid string
  @Test
  void test_invalidTableNumberString() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", "abc");

    ResponseEntity<?> response = tableSessionService.createSession(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 7 - validate token successfully
  @Test
  void test_Valid_successful() {
    Map<String, Object> createRequest = new HashMap<>();
    createRequest.put("tableNumber", 2);


    when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));
    ResponseEntity<?> createResponse = tableSessionService.createSession(createRequest);
    Map<String, Object> createBody = (Map<String, Object>) createResponse.getBody();

    String token = (String) createBody.get("token");
    
    Map<String, Object> validateRequest = new HashMap<>();
    validateRequest.put("tableNumber", 2);
    validateRequest.put("token", token);
    
    when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));
    ResponseEntity<?> validateResponse = tableSessionService.validateSession(validateRequest);

    assertEquals(HttpStatus.OK, validateResponse.getStatusCode());
    Map<String, Object> validatebody = (Map<String, Object>) validateResponse.getBody();
    
    assertTrue((Boolean) validatebody.get("valid"));
    assertEquals(2, validatebody.get("tableNumber"));
    assertNotNull(validatebody.get("expiresAt"));
    
  }

  // test 8 - BAD_REQUEST when tableNumber is missing - validation
  @Test
  void test_valid_missingTableNumber_badRequest() {
    Map<String, Object> request = new HashMap<>();
    request.put("token", "test.token");

    ResponseEntity<?> response = tableSessionService.validateSession(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertFalse((Boolean) body.get("valid"));

  }

  // test 9 - BAD_REQUEST when token is missing - validation
  @Test
  void test_valid_missingToken_badRequest() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 6);

    ResponseEntity<?> response = tableSessionService.validateSession(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertFalse((Boolean) body.get("valid"));
  }

  // TEST 10 - returns 401 when token has wrong format
  @Test
  void testValidateSession_invalidTokenFormat_returnsUnauthorized() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 2);
    request.put("token", "invalid-format");

    ResponseEntity<?> response = tableSessionService.validateSession(request);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertFalse((Boolean) body.get("valid"));
  }

  // TEST 11 - returns 401 when token has wrong signature
  @Test
  void testValidateSession_wrongSignature_returnsUnauthorized() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 2);
    request.put("token", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.wrong-signature");

    ResponseEntity<?> response = tableSessionService.validateSession(request);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    Map<String, Object> body = (Map<String, Object>) response.getBody();
    assertFalse((Boolean) body.get("valid"));
  }

  // TEST 12 - returns 401 when token table number doesn't match req
  @Test
  void testValidateSession_tableNumberMismatch_returnsUnauthorized() {
    Map<String, Object> createRequest = new HashMap<>();
    createRequest.put("tableNumber", 2);
    when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));
    ResponseEntity<?> createResponse = tableSessionService.createSession(createRequest);
    Map<String, Object> createBody = (Map<String, Object>) createResponse.getBody();
    String token = (String) createBody.get("token");

    Map<String, Object> validateRequest = new HashMap<>();
    validateRequest.put("tableNumber", 10);
    validateRequest.put("token", token);

    ResponseEntity<?> validateResponse = tableSessionService.validateSession(validateRequest);

    assertEquals(HttpStatus.UNAUTHORIZED, validateResponse.getStatusCode());
    Map<String, Object> validateBody = (Map<String, Object>) validateResponse.getBody();
    assertFalse((Boolean) validateBody.get("valid"));
  }

  // TEST 13 - returns 401 when table doesn't exist
 @Test
 void testValidateSession_tableDoesNotExist_returnsUnauthorized() {
   Map<String, Object> createRequest = new HashMap<>();
   createRequest.put("tableNumber", 2);
   when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));
   ResponseEntity<?> createResponse = tableSessionService.createSession(createRequest);
   Map<String, Object> createBody = (Map<String, Object>) createResponse.getBody();
   String token = (String) createBody.get("token");

   Map<String, Object> validateRequest = new HashMap<>();
   validateRequest.put("tableNumber", 2);
   validateRequest.put("token", token);
   when(tableRepository.findByTableNumber(2)).thenReturn(Optional.empty());

   ResponseEntity<?> validateResponse = tableSessionService.validateSession(validateRequest);

   assertEquals(HttpStatus.UNAUTHORIZED, validateResponse.getStatusCode());
   Map<String, Object> validateBody = (Map<String, Object>) validateResponse.getBody();
   assertFalse((Boolean) validateBody.get("valid"));
 }

 // TEST 14 - returns 401 when token payload is invalid Base64
 @Test
 void testValidateSession_invalidBase64Payload_returnsUnauthorized() {
   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", "%%%invalid%%%." + "signature");

   ResponseEntity<?> response = tableSessionService.validateSession(request);

   assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
   Map<String, Object> body = (Map<String, Object>) response.getBody();
   assertFalse((Boolean) body.get("valid"));
 }

 // TEST 15 - returns 401 when token is expired
 @Test
 void testValidateSession_expiredToken_returnsUnauthorized() {
   long expiredTime = Instant.now().toEpochMilli() - 10000;
   String payload = "2:" + expiredTime + ":" + UUID.randomUUID().toString();
   String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   
   // We need to sign it correctly to bypass signature check
   String signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   String token = encodedPayload + "." + signature;

   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", token);
   
   when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));

   ResponseEntity<?> response = tableSessionService.validateSession(request);

   assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
   assertFalse((Boolean) ((Map<String, Object>) response.getBody()).get("valid"));
 }

 // TEST 15b - returns 401 when token is exactly now (boundary)
 @Test
 void testValidateSession_tokenExactlyNow_returnsUnauthorized() {
   long now = Instant.now().toEpochMilli();
   String payload = "2:" + now + ":" + UUID.randomUUID().toString();
   String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   String signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   String token = encodedPayload + "." + signature;

   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", token);
   
   when(tableRepository.findByTableNumber(2)).thenReturn(Optional.of(testTable));
   assertEquals(HttpStatus.UNAUTHORIZED, tableSessionService.validateSession(request).getStatusCode());
 }

 // TEST 16 - returns 401 when payload parts are missing
 @Test
 void testValidateSession_missingPayloadParts_returnsUnauthorized() {
   String payload = "2"; // Only one part
   String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   String signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   String token = encodedPayload + "." + signature;

   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", token);

   ResponseEntity<?> response = tableSessionService.validateSession(request);

   assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
 }

 // TEST 17 - returns 401 when payload contains non-numeric values where expected
 @Test
 void testValidateSession_nonNumericPayload_returnsUnauthorized() {
   String payload = "abc:def:ghi";
   String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   String signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   String token = encodedPayload + "." + signature;

   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", token);

   ResponseEntity<?> response = tableSessionService.validateSession(request);

   assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
 }

 // TEST 18 - constructor logic for environment variables
 @Test
 void testConstructor_environmentVariables() {
   // Case 1: Secret is set
   TableSessionService service1 = new TableSessionService(tableRepository, "configured-secret");
   assertEquals("configured-secret", ReflectionTestUtils.getField(service1, "tableSessionSecret"));

   // Case 2: Secret is blank
   TableSessionService service2 = new TableSessionService(tableRepository, "   ");
   assertNotNull(ReflectionTestUtils.getField(service2, "tableSessionSecret"));
   assertTrue(!((String) ReflectionTestUtils.getField(service2, "tableSessionSecret")).isBlank());
   
   // Case 3: Secret is null
   TableSessionService service3 = new TableSessionService(tableRepository, null);
   assertNotNull(ReflectionTestUtils.getField(service3, "tableSessionSecret"));
 }

 // TEST 19 - parseTableNumber edge cases
 @Test
 void testParseTableNumber_edgeCases() {
   Map<String, Object> request = new HashMap<>();
   
   // Blank string
   request.put("tableNumber", "  ");
   assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.createSession(request).getStatusCode());

   request.put("tableNumber", new Object());
   assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.createSession(request).getStatusCode());
   
   // Value is null
   request.put("tableNumber", null);
   assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.createSession(request).getStatusCode());
 }

 // TEST 20 - Payload parsing failures
 @Test
 void testValidateSession_metadataParsingFailure() {
   // Table number is non-numeric in payload
   String payload = "invalid:12345678:nonce";
   String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   String signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   String token = encodedPayload + "." + signature;

   Map<String, Object> request = new HashMap<>();
   request.put("tableNumber", 2);
   request.put("token", token);
   
   assertEquals(HttpStatus.UNAUTHORIZED, tableSessionService.validateSession(request).getStatusCode());

   // Expires at is non-numeric
   payload = "2:invalid:nonce";
   encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
   signature = (String) ReflectionTestUtils.invokeMethod(tableSessionService, "signPayload", encodedPayload);
   token = encodedPayload + "." + signature;
   request.put("token", token);
   
   assertEquals(HttpStatus.UNAUTHORIZED, tableSessionService.validateSession(request).getStatusCode());
 }

 // TEST 21 - parseTableNumber direct testing
 @Test
 void testParseTableNumber_Direct() {
     // Reflection to call private method
     
     // Case 1: Number
     assertEquals(5, (Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", 5L));
     assertEquals(10, (Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", 10));
     
     // Case 2: Valid String
     assertEquals(7, (Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", "7"));
     
     // Case 3: Blank String
     assertNull((Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", "  "));
     assertNull((Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", ""));
     
     // Case 4: Invalid String
     assertNull(ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", "not-a-number"));
     
     // Case 5: Null
     assertNull(ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", (Object)null));
     
     // Case 6: Other object
     assertNull(ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", new Object()));
     
     // Case 7: Double
     assertEquals(5, (Integer) ReflectionTestUtils.invokeMethod(tableSessionService, "parseTableNumber", 5.7));
 }

 // TEST 22 - validateSession edge cases for branches
 @Test
 void testValidateSession_tokenPartsFailure() {
    Map<String, Object> request = new HashMap<>();
    request.put("tableNumber", 2);
    
    // Token with no dots
    request.put("token", "nodots");
    assertEquals(HttpStatus.UNAUTHORIZED, tableSessionService.validateSession(request).getStatusCode());
    
    // Token with too many dots
    request.put("token", "too.many.dots");
    assertEquals(HttpStatus.UNAUTHORIZED, tableSessionService.validateSession(request).getStatusCode());
 }

 @Test
 void testValidateSession_nullRequestValues() {
    Map<String, Object> request = new HashMap<>();
    // Both missing
    assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.validateSession(request).getStatusCode());
    
    // Table missing
    request.put("token", "val");
    assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.validateSession(request).getStatusCode());
    
    // Token missing
    request.remove("token");
    request.put("tableNumber", 2);
    assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.validateSession(request).getStatusCode());
    
    // Token is blank
    request.put("token", "   ");
    ResponseEntity<?> response = tableSessionService.validateSession(request);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    
    // Token is empty
    request.put("token", "");
    assertEquals(HttpStatus.BAD_REQUEST, tableSessionService.validateSession(request).getStatusCode());
 }
}
