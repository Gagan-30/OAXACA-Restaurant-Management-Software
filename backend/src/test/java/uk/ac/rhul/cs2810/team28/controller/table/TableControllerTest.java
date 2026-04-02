package uk.ac.rhul.cs2810.team28.controller.table;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.table.TableSessionService;

@ExtendWith(MockitoExtension.class)
class TableControllerTest {

    @Mock private TableRepository tableRepository;
    @Mock private UserRepository userRepository;
    @Mock private TableSessionService tableSessionService;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private TableController tableController;

    private RestaurantTable testTable;
    private User testWaiter;

    @BeforeEach
    void setUp() {
        testTable = new RestaurantTable();
        testTable.setTableNumber(5);
        testTable.setCapacity(4);
        testTable.setSection("Main");

        testWaiter = new User();
        testWaiter.setName("John Waiter");
    }

    // ==========================================
    // GET TABLES TESTS
    // ==========================================

    @Test
    void getAllTables_ReturnsList() {
        when(tableRepository.findAll()).thenReturn(List.of(testTable));
        List<RestaurantTable> result = tableController.getAllTables();
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getTableNumber());
    }

    @Test
    void getAvailableTables_ReturnsList() {
        when(tableRepository.findByAssignedWaiterIsNull()).thenReturn(List.of(testTable));
        List<RestaurantTable> result = tableController.getAvailableTables();
        assertEquals(1, result.size());
    }

    @Test
    void getTablesByWaiter_Success_ReturnsList() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testWaiter));
        when(tableRepository.findByAssignedWaiter(testWaiter)).thenReturn(List.of(testTable));

        List<RestaurantTable> result = tableController.getTablesByWaiter(1L);
        assertEquals(1, result.size());
    }

    @Test
    void getTablesByWaiter_WaiterNotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> tableController.getTablesByWaiter(99L));
    }

    // ==========================================
    // CREATE/UPDATE/DELETE TESTS
    // ==========================================

    @Test
    void createTable_SetsDefaultsAndSaves() {
        when(tableRepository.save(any(RestaurantTable.class))).thenAnswer(i -> i.getArguments()[0]);

        ResponseEntity<RestaurantTable> response = tableController.createTable(testTable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().getCurrentGuests());
        assertFalse(response.getBody().isOccupied());
    }

    @Test
    void updateTable_TableNotFound_ThrowsException() {
        when(tableRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> tableController.updateTable(99L, testTable));
    }

    @Test
    void updateTable_WithNullFields_IgnoresNulls() {
        RestaurantTable updateData = new RestaurantTable(); // All fields null

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any(RestaurantTable.class))).thenAnswer(i -> i.getArguments()[0]);

        ResponseEntity<RestaurantTable> response = tableController.updateTable(1L, updateData);

        // Original values should be preserved
        assertEquals(5, response.getBody().getTableNumber());
        assertEquals(4, response.getBody().getCapacity());
        assertEquals("Main", response.getBody().getSection());
    }

    @Test
    void updateTable_WithValidFields_UpdatesAll() {
        RestaurantTable updateData = new RestaurantTable();
        updateData.setTableNumber(10);
        updateData.setCapacity(6);
        updateData.setSection("Patio");

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any(RestaurantTable.class))).thenAnswer(i -> i.getArguments()[0]);

        ResponseEntity<RestaurantTable> response = tableController.updateTable(1L, updateData);

        assertEquals(10, response.getBody().getTableNumber());
        assertEquals(6, response.getBody().getCapacity());
        assertEquals("Patio", response.getBody().getSection());
    }

    @Test
    void deleteTable_Exists_ReturnsOk() {
        when(tableRepository.existsById(1L)).thenReturn(true);
        ResponseEntity<Void> response = tableController.deleteTable(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(tableRepository).deleteById(1L);
    }

    @Test
    void deleteTable_NotExists_ReturnsNotFound() {
        when(tableRepository.existsById(99L)).thenReturn(false);
        ResponseEntity<Void> response = tableController.deleteTable(99L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(tableRepository, never()).deleteById(anyLong());
    }

    // ==========================================
    // SESSION TESTS
    // ==========================================

    @Test
    void createCustomerTableSession_DelegatesToService() {
        Map<String, Object> request = Map.of("tableNumber", 5);
        ResponseEntity<Object> mockResponse = ResponseEntity.ok().build();

        // Use generic typing tricks to mock the wildcard ResponseEntity<?>
        doReturn(mockResponse).when(tableSessionService).createSession(request);

        ResponseEntity<?> response = tableController.createCustomerTableSession(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void validateCustomerTableSession_DelegatesToService() {
        Map<String, Object> request = Map.of("token", "12345");
        ResponseEntity<Object> mockResponse = ResponseEntity.ok().build();

        doReturn(mockResponse).when(tableSessionService).validateSession(request);

        ResponseEntity<?> response = tableController.validateCustomerTableSession(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // ==========================================
    // ASSIGN/UNASSIGN WAITER TESTS
    // ==========================================

    @Test
    void assignWaiter_TableNotFound_ThrowsException() {
        Map<String, Long> request = Map.of("waiterId", 2L);
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> tableController.assignWaiter(1L, request));
    }

    @Test
    void assignWaiter_WaiterNotFound_ThrowsException() {
        Map<String, Long> request = Map.of("waiterId", 99L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> tableController.assignWaiter(1L, request));
    }

    @Test
    void assignWaiter_Success_UpdatesAndNotifies() {
        Map<String, Long> request = Map.of("waiterId", 2L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(userRepository.findById(2L)).thenReturn(Optional.of(testWaiter));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.assignWaiter(1L, request);

        assertEquals(testWaiter, response.getBody().getAssignedWaiter());
        verify(notificationService).notifyTableStatusChanged(eq(5), anyString());
    }

    @Test
    void unassignWaiter_TableNotFound_ThrowsException() {
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> tableController.unassignWaiter(1L));
    }

    @Test
    void unassignWaiter_Success_UpdatesAndNotifies() {
        testTable.setAssignedWaiter(testWaiter);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.unassignWaiter(1L);

        assertNull(response.getBody().getAssignedWaiter());
        verify(notificationService).notifyTableStatusChanged(eq(5), anyString());
    }

    // ==========================================
    // UPDATE OCCUPANCY BRANCH TESTS
    // ==========================================

    @Test
    void updateOccupancy_TableNotFound_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> tableController.updateOccupancy(99L, new HashMap<>()));
    }

    @Test
    void updateOccupancy_ValidNumber_WithinCapacity() {
        Map<String, Object> request = new HashMap<>();
        request.put("occupied", true);
        request.put("currentGuests", 3); // 3 is a valid Number and < capacity (4)

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);

        assertTrue(response.getBody().isOccupied());
        assertEquals(3, response.getBody().getCurrentGuests());
        verify(notificationService).notifyTableStatusChanged(anyInt(), anyString());
    }

    @Test
    void updateOccupancy_NegativeGuests_ClampsToZero() {
        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", -5); // Branch: Math.max(0, currentGuests)

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertEquals(0, response.getBody().getCurrentGuests());
    }

    @Test
    void updateOccupancy_GuestsExceedsCapacity_ClampsToCapacity() {
        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", 10); // Branch: Math.min(currentGuests, capacity)

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertEquals(4, response.getBody().getCurrentGuests()); // Clamped to capacity of 4
    }

    @Test
    void updateOccupancy_NullOrInvalidGuestType_DefaultsToZero() {
        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", "not a number"); // Branch: !(guestsObj instanceof Number)

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertEquals(0, response.getBody().getCurrentGuests());
    }

    @Test
    void updateOccupancy_NullCapacity_SkipsCapacityClamp() {
        testTable.setCapacity(null); // Branch: table.getCapacity() == null

        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", 15);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertEquals(15, response.getBody().getCurrentGuests()); // No clamping occurred
    }

    @Test
    void updateOccupancy_ZeroCapacity_SkipsCapacityClamp() {
        testTable.setCapacity(0); // Branch: table.getCapacity() > 0 is FALSE

        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", 15);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertEquals(15, response.getBody().getCurrentGuests()); // No clamping occurred
    }

    @Test
    void updateOccupancy_ExplicitFalseOccupied() {
        Map<String, Object> request = new HashMap<>();
        request.put("occupied", false); // Branch: Boolean.TRUE.equals(false)

        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertFalse(response.getBody().isOccupied());
    }

    @Test
    void assignWaiter_MissingIdInRequest_ThrowsException() {
        Map<String, Long> request = new HashMap<>(); // Empty map
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(userRepository.findById(null)).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> tableController.assignWaiter(1L, request));
    }

    @Test
    void updateOccupancy_WithFloatingPointNumber_Works() {
        Map<String, Object> request = new HashMap<>();
        request.put("currentGuests", 3.5); // Number, but not Integer
        
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(tableRepository.save(any())).thenReturn(testTable);

        ResponseEntity<RestaurantTable> response = tableController.updateOccupancy(1L, request);
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getCurrentGuests()); // number.intValue() -> 3
    }
}