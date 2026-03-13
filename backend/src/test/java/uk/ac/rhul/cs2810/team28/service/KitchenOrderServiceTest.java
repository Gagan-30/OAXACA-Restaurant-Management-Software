package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
}
