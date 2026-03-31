package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.table.TableStatus;
import uk.ac.rhul.cs2810.team28.model.user.User;

/**
 * Test class for RestarauntTable.
 */
public class RestaurantTableTest {
  private RestaurantTable table;
  private Order testOrder;

  @BeforeEach
  void setUp() {
    table = new RestaurantTable();
    table.setTableNumber(2);
    table.setCapacity(4);
    table.setSection("A");

    testOrder = new Order();
    ReflectionTestUtils.setField(testOrder, "id", 100L);

  }

  // Test 1 - test default constructor
  @Test
  void testDefaultConstructor() {
    RestaurantTable newTable = new RestaurantTable();

    assertNull(newTable.getId());
    assertNull(newTable.getTableNumber());
    assertNull(newTable.getAssignedWaiter());
    assertFalse(newTable.isOccupied());
    assertEquals(0, newTable.getCurrentGuests());
    assertNull(newTable.getCapacity());
    assertNull(newTable.getSection());
    assertEquals(TableStatus.AVAILABLE, newTable.getTableStatus());
    assertFalse(newTable.isPaymentRequested());
    assertNull(newTable.getCurrentOrderId());
    // assertNotNull(newTable.getLastUpdated());

  }

  // Test 2 - test constructor with valid fields
  @Test
  void testValidConstructor() {
    RestaurantTable newTable = new RestaurantTable(1, 8, "C");
    assertEquals(1, newTable.getTableNumber());
    assertEquals(8, newTable.getCapacity());
    assertEquals("C", newTable.getSection());
    assertEquals(TableStatus.AVAILABLE, newTable.getTableStatus());
    assertNotNull(newTable.getLastUpdated());
    assertFalse(newTable.isOccupied());
    assertEquals(0, newTable.getCurrentGuests());

  }

  // Test 3 - test getters and setters
  @Test
  void testGettersSetters() {
    User waiter = new User();
    waiter.setName("Che");

    LocalDateTime now = LocalDateTime.now();

    table.setAssignedWaiter(waiter);
    table.setOccupied(true);
    table.setCurrentGuests(3);
    table.setPaymentRequested(true);
    table.setTableStatus(TableStatus.OCCUPIED);
    table.setCurrentOrderId(10L);
    table.setLastUpdated(now);

    assertEquals(waiter, table.getAssignedWaiter());
    assertTrue(table.isOccupied());
    assertEquals(3, table.getCurrentGuests());
    assertTrue(table.isPaymentRequested());
    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
    assertEquals(10L, table.getCurrentOrderId());
    assertEquals(now, table.getLastUpdated());

  }

  // Test 4 - null order
  @Test
  void testNullOrder() {
    table.updateStatusFromOrder(null);

    assertEquals(TableStatus.AVAILABLE, table.getTableStatus());
    assertNull(table.getCurrentOrderId());
    assertFalse(table.isOccupied());
    assertNotNull(table.getLastUpdated());
  }

  // test 5 - status with ACCEPT_PENDING
  @Test
  void testAcceptPendingStatus() {
    testOrder.setOrderStatus(OrderStatus.ACCEPT_PENDING);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.ORDERING, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 6 - status with PENDING
  @Test
  void testPendingStatus() {
    testOrder.setOrderStatus(OrderStatus.PENDING);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.ORDERING, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 7 - status with IN_PROGRESS
  @Test
  void testInProgressStatus() {
    testOrder.setOrderStatus(OrderStatus.IN_PROGRESS);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.WAITING_FOR_FOOD, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 8 - status with READY
  @Test
  void testReadytatus() {
    testOrder.setOrderStatus(OrderStatus.READY);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.WAITING_FOR_FOOD, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 9 - status with REDONE
  @Test
  void testRedoneStatus() {
    testOrder.setOrderStatus(OrderStatus.REDONE);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.WAITING_FOR_FOOD, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 10 - status with SERVED
  @Test
  void testServedStatus() {
    testOrder.setOrderStatus(OrderStatus.SERVED);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.READY_TO_PAY, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 11 - status with CANCELLED
  @Test
  void testCancelledStatus() {
    testOrder.setOrderStatus(OrderStatus.CANCELLED);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 12 - status with REDO_REQUESTED
  @Test
  void testRedoRequestedStatus() {
    testOrder.setOrderStatus(OrderStatus.REDO_REQUESTED);

    table.updateStatusFromOrder(testOrder);

    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
    assertEquals(100L, table.getCurrentOrderId());
    assertNotNull(table.getLastUpdated());
    assertTrue(table.isOccupied());
  }

  // test 13 - exception case
  @Test
  void testDefaultCase() throws Exception {
    java.lang.reflect.Field field = OrderStatus.class.getDeclaredFields()[0];
    field.setAccessible(true);

    table.setTableStatus(TableStatus.OCCUPIED);
    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
  }

  // test 14 - test setId
  @Test
  void testSetId() {
    RestaurantTable newTable = new RestaurantTable();
    newTable.setId(12l);
    assertEquals(12l, newTable.getId());

  }

  // test 15 - paymentRequested is null
  @Test
  void testPaymentRequestedNull() {
    RestaurantTable newTable = new RestaurantTable();
    assertFalse(newTable.isPaymentRequested());
  }

  // test 16 - tablestatus is OCCUPIED
  @Test
  void testSetTableStatusOccupied() {
    table.setTableStatus(TableStatus.OCCUPIED);
    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
  }

  // test 17 - updateStatus with null guestCount
  @Test
  void testUpdateStatusWithNullGuestCount() {
    testOrder.setGuestCount(null);
    testOrder.setOrderStatus(OrderStatus.IN_PROGRESS);
    table.updateStatusFromOrder(testOrder);
    assertEquals(1, table.getCurrentGuests());
  }

  // test 18 - updateStatus with explicit guestCount
  @Test
  void testUpdateStatusWithExplicitGuestCount() {
    testOrder.setGuestCount(5);
    testOrder.setOrderStatus(OrderStatus.SERVED);
    table.updateStatusFromOrder(testOrder);
    assertEquals(5, table.getCurrentGuests());
  }

  // test 19 - isPaymentRequested explicit false
  @Test
  void testIsPaymentRequestedExplicitFalse() {
    table.setPaymentRequested(false);
    assertFalse(table.isPaymentRequested());
  }

  // test 20 - isPaymentRequested null for real
  @Test
  void testIsPaymentRequestedRealNull() {
    org.springframework.test.util.ReflectionTestUtils.setField(table, "paymentRequested", null);
    assertFalse(table.isPaymentRequested());
  }

  // test 21 - READY_TO_PAY falls into default branch
  @Test
  void testReadyToPayStatusFallsToDefault() {
    testOrder.setOrderStatus(OrderStatus.READY_TO_PAY);
    table.updateStatusFromOrder(testOrder);
    assertEquals(TableStatus.OCCUPIED, table.getTableStatus());
  }
}
