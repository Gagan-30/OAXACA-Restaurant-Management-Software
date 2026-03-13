package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;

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
  
}
