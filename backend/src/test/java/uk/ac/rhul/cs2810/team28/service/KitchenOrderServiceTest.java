package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doThrow;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.KitchenOrderService;

/**
 * Basic unit tests for KitchenOrderService.
 */
class KitchenOrderServiceTest {
	
	private OrderRepository orderRepository;
	  private KitchenOrderService kitchenOrderService;
	  private NotificationService notificationService;

	  @BeforeEach
	  void setUp() {
	    orderRepository = mock(OrderRepository.class);
	    notificationService = mock(NotificationService.class);
	    kitchenOrderService = new KitchenOrderService(orderRepository, notificationService);
	  }

	  /**
	   * Test 1 - Order id cannot be null.
	   */
	  @Test
	  void validateOrderIsPending_nullId_throwsException() {
	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.validateOrderIsPending(null);
	    });
	  }
	  
	  /**
	   * Test 2 - Order must exist.
	   */
	  @Test
	  void validateOrderIsPending_orderNotFound_throwsException() {
	    Long orderId = 1L;
	    when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.validateOrderIsPending(orderId);
	    });
	  }

	  /**
	   * Test 3 - Order must be in PENDING state.
	   */
	  @Test
	  void validateOrderIsPending_notPending_throwsException() {
	    Long orderId = 2L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.IN_PROGRESS);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.validateOrderIsPending(orderId);
	    });
	  }
	  
	  /**
	   * Test 4 - confirmOrder should set IN_PROGRESS and updatedAt.
	   */
	  @Test
	  void confirmOrder_updatesStatusAndUpdatedAt() {
	    Long orderId = 3L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = kitchenOrderService.confirmOrder(orderId);

	    assertEquals(OrderStatus.IN_PROGRESS, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Test 5 - rejectOrder should set CANCELLED and updatedAt.
	   */
	  @Test
	  void rejectOrder_updatesStatusAndUpdatedAt() {
	    Long orderId = 4L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = kitchenOrderService.rejectOrder(orderId);

	    assertEquals(OrderStatus.CANCELLED, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	  }
	  
	  /**
	   * Test 6 - validateOrderIsPending should return the order when status is PENDING.
	   */
	  @Test
	  void validateOrderIsPending_validPendingOrder_returnsOrder() {
	    Long orderId = 5L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    Order result = kitchenOrderService.validateOrderIsPending(orderId);

	    assertSame(order, result);
	  }

	  /**
	   * Test 7 - markOrderReady should throw exception when id is null.
	   */
	  @Test
	  void markOrderReady_nullId_throwsException() {
	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.markOrderReady(null, 1L);
	    });
	  }

	  /**
	   * Test 8 - markOrderReady should throw exception when order is not found.
	   */
	  @Test
	  void markOrderReady_orderNotFound_throwsException() {
	    Long orderId = 6L;
	    when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.markOrderReady(orderId, 1L);
	    });
	  }

	  /**
	   * Test 9 - markOrderReady should throw exception for invalid order status.
	   */
	  @Test
	  void markOrderReady_invalidStatus_throwsException() {
	    Long orderId = 7L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.CANCELLED);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.markOrderReady(orderId, 1L);
	    });
	  }

	  /**
	   * Test 10 - markOrderReady should set READY when order is IN_PROGRESS.
	   */
	  @Test
	  void markOrderReady_inProgress_setsReady() {
	    Long orderId = 8L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.IN_PROGRESS);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = kitchenOrderService.markOrderReady(orderId, 1L);

	    assertEquals(OrderStatus.READY, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Test 11 - markOrderReady should set READY when order is PENDING.
	   */
	  @Test
	  void markOrderReady_pending_setsReady() {
	    Long orderId = 9L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = kitchenOrderService.markOrderReady(orderId, 1L);

	    assertEquals(OrderStatus.READY, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	    assertNotNull(result.getConfirmedByKitchenAt());
	  }

	  /**
	   * Test 12 - markOrderReady should set REDONE when order is REDO_REQUESTED.
	   */
	  @Test
	  void markOrderReady_redoRequested_setsRedone() {
	    Long orderId = 10L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.REDO_REQUESTED);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = kitchenOrderService.markOrderReady(orderId, 1L);

	    assertEquals(OrderStatus.REDONE, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Test 13 - markOrderReady should still save order even if notification fails.
	   */
	  @Test
	  void markOrderReady_notificationFails_stillSavesOrder() {
	    Long orderId = 11L;
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.IN_PROGRESS);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	    when(orderRepository.save(order)).thenReturn(order);

	    doThrow(new RuntimeException("Notification failed"))
	        .when(notificationService).notifyWaiterOrderReady(order, 1L);

	    Order result = kitchenOrderService.markOrderReady(orderId, 1L);

	    assertEquals(OrderStatus.READY, result.getOrderStatus());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Test 14 - getTimeSinceOrder should throw exception when order is not found.
	   */
	  @Test
	  void getTimeSinceOrder_orderNotFound_throwsException() {
	    Long orderId = 12L;
	    when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.getTimeSinceOrder(orderId);
	    });
	  }

	  /**
	   * Test 15 - getTimeSinceOrder should return message when createdAt is null.
	   */
	  @Test
	  void getTimeSinceOrder_createdAtNull_returnsMessage() {
	    Long orderId = 13L;
	    Order order = new Order();
	    order.setCreatedAt(null);

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertEquals("Creation time not available", result);
	  }

	  /**
	   * Test 16 - getTimeSinceOrder should return minutes string when under one hour.
	   */
	  @Test
	  void getTimeSinceOrder_underOneHour_returnsMinutes() {
	    Long orderId = 14L;
	    Order order = new Order();
	    order.setCreatedAt(LocalDateTime.now().minusMinutes(15));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertNotNull(result);
	  }
	  
	  /**
	   * Test 17 - getTimeSinceOrder should return hours and minutes string when over one hour.
	   */
	  @Test
	  void getTimeSinceOrder_overOneHour_returnsHoursAndMinutes() {
	    Long orderId = 15L;
	    Order order = new Order();
	    order.setCreatedAt(LocalDateTime.now().minusHours(2).minusMinutes(10));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertNotNull(result);
	  }

	  /**
	   * Test 18 - getTimeSinceOrder handles singular/plural for 1 hour and 1 minute.
	   */
	  @Test
	  void getTimeSinceOrder_singular_returnsCorrectString() {
	    Long orderId = 16L;
	    Order order = new Order();
	    // 1 hour and 1 minute ago
	    order.setCreatedAt(LocalDateTime.now().minusHours(1).minusMinutes(1).minusSeconds(1));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertEquals("1 hour 1 minute", result);
	  }

	  /**
	   * Test 19 - getTimeSinceOrder handles plural for hours and minutes.
	   */
	  @Test
	  void getTimeSinceOrder_plural_returnsCorrectString() {
	    Long orderId = 17L;
	    Order order = new Order();
	    // 2 hours and 2 minutes ago
	    order.setCreatedAt(LocalDateTime.now().minusHours(2).minusMinutes(2).minusSeconds(1));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertEquals("2 hours 2 minutes", result);
	  }

	  /**
	   * Test 20 - getTimeSinceOrder handles singular minute when hours is 0.
	   */
	  @Test
	  void getTimeSinceOrder_singularMinuteOnly_returnsCorrectString() {
	    Long orderId = 18L;
	    Order order = new Order();
	    // 1 minute ago
	    order.setCreatedAt(LocalDateTime.now().minusMinutes(1).minusSeconds(1));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertEquals("1 minute", result);
	  }

	  /**
	   * Test 21 - getTimeSinceOrder handles plural minutes only.
	   */
	  @Test
	  void getTimeSinceOrder_pluralMinutesOnly_returnsCorrectString() {
	    Long orderId = 19L;
	    Order order = new Order();
	    // 2 minutes ago
	    order.setCreatedAt(LocalDateTime.now().minusMinutes(2).minusSeconds(1));

	    when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

	    String result = kitchenOrderService.getTimeSinceOrder(orderId);

	    assertEquals("2 minutes", result);
	  }

	  /**
	   * Test 22 - markOrderReady throws exception for null id.
	   */
	  @Test
	  void markOrderReady_nullId_throwsException_Direct() {
	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.markOrderReady(null, 1L);
	    });
	  }
}
