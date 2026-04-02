package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;

/**
 * Tests status changes and timestamp updates in Order.
 */
class OrderTest {

  /**
   * Changes status to ACCEPT_PENDING and sets waiter confirmation and updated time.
   */
  @Test // Test 1
  void acceptOrder_setsStatusAndTimestamps() {
    Order order = new Order();

    order.acceptOrder();

    assertEquals(OrderStatus.ACCEPT_PENDING, order.getOrderStatus());
    assertNotNull(order.getConfirmedWaiterAt());
    assertNotNull(order.getUpdatedAt());
  }
  
  /**
   * Changes status to IN_PROGRESS and sets kitchen confirmation and updated time.
   */
  @Test // Test 2
  void startPreparing_setsStatusAndTimestamps() {
    Order order = new Order();

    order.startPreparing();

    assertEquals(OrderStatus.IN_PROGRESS, order.getOrderStatus());
    assertNotNull(order.getConfirmedByKitchenAt());
    assertNotNull(order.getUpdatedAt());
  }

  /**
   * Changes status to CANCELLED and updates updated time.
   */
  @Test // Test 3
  void cancelOrder_setsStatusAndUpdatedAt() {
    Order order = new Order();

    order.cancelOrder();

    assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    assertNotNull(order.getUpdatedAt());
  }
  
  /**
   * Changes status to READY and updates updated time.
   */
  @Test // Test 4
  void readyToServe_setsStatusAndUpdatedAt() {
    Order order = new Order();
    order.setUpdatedAt(null);

    order.readyToServe();

    assertEquals(OrderStatus.READY, order.getOrderStatus());
    assertNotNull(order.getUpdatedAt());
  }
  
  /**
   * Changes state to REDO_REQUESTED and updates updated time.
   */
  @Test // Test 5
  void requestRedo_setsStatusAndUpdatedAt() {
    Order order = new Order();

    order.requestRedo();

    assertEquals(OrderStatus.REDO_REQUESTED, order.getOrderStatus());
    assertNotNull(order.getUpdatedAt());
  }
  
  /**
   * Test to see if the SEVERED and REDONE is updated and with timestamps
   */
  @Test // Test 6
  void servedStatusUpdatesCorrectlyTest() {
    Order order = new Order();

    order.served();

    assertEquals(OrderStatus.SERVED, order.getOrderStatus());
    assertNotNull(order.getUpdatedAt());

    order.redoReadyToServe();

    assertEquals(OrderStatus.REDONE, order.getOrderStatus());
    assertNotNull(order.getUpdatedAt());
  }


  /**
   * Adds an order item and sets its back-reference to this order.
   */
  @Test // Test 7
  void addOrderItemTest() {
    Order order = new Order();
    OrderItem item = new OrderItem();

    order.addOrderItem(item);

    assertEquals(1, order.getOrderItems().size());
    assertTrue(order.getOrderItems().contains(item));
    assertEquals(order, item.getOrder());
  }

  /**
   * Removes an order item and clears its back-reference.
   */
  @Test // Test 8
  void removeOrderItemTest() {
    Order order = new Order();
    OrderItem item = new OrderItem();
    order.addOrderItem(item);

    order.removeOrderItem(item);

    assertFalse(order.getOrderItems().contains(item));
    assertNull(item.getOrder());
  }

  /**
   * Testing getters and setters.
   */
  @Test // Test 9
  void testingGetterAndSetters() {
    Order order = new Order();

    order.setId(15L);

    assertEquals(15L, order.getId());
  }

  /**
   * Tests table number getter and setter.
   */
  @Test // Test 10
  void tableNumberTest() {
    Order order = new Order();

    order.setTableNumber(7);

    assertEquals(7, order.getTableNumber());
  }

  /**
   * Tests createdAt getter and setter.
   */
  @Test // Test 11
  void createdAtTest() {
    Order order = new Order();
    LocalDateTime now = LocalDateTime.now();

    order.setCreatedAt(now);

    assertEquals(now, order.getCreatedAt());
  }

  /**
   * Tests confirmedByWaiterA.
   */
  @Test // Test 13
  void confirmedByWaiterAtTest() {
    Order order = new Order();
    LocalDateTime now = LocalDateTime.now();

    order.setConfirmedByWaiterAt(now);

    assertEquals(now, order.getConfirmedWaiterAt());
  }

  /**
   * Tests confirmedByKitchenAt.
   */
  @Test // Test 14
  void confirmedByKitchenAtTest() {
    Order order = new Order();
    LocalDateTime now = LocalDateTime.now();

    order.setConfirmedByKitchenAt(now);

    assertEquals(now, order.getConfirmedByKitchenAt());
  }

  /**
   * Tests pickedUp
   */
  @Test // Test 15
  void pickedUpTest() {
    Order order = new Order();

    order.setPickedUp(true);

    assertTrue(order.getPickedUp());
  }

  /**
   * Tests table .
   */
  @Test // Test 16
  void table_getterAndSetter_workCorrectly() {
    Order order = new Order();
    RestaurantTable table = new RestaurantTable();

    order.setTable(table);

    assertEquals(table, order.getTable());
  }

  /**
   * Tests assigned waiter .
   */
  @Test // Test 17
  void assignedWaiterTest() {
    Order order = new Order();
    User waiter = new User();

    order.setAssignedWaiter(waiter);

    assertEquals(waiter, order.getAssignedWaiter());
  }

  /**
   * Tests payment.
   */
  @Test // Test 18
  void paymentTest() {
    Order order = new Order();
    Payment payment = new Payment();

    order.setPayment(payment);

    assertEquals(payment, order.getPayment());
  }

}
