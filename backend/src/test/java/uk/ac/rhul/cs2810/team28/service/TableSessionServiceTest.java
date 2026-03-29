package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
}
