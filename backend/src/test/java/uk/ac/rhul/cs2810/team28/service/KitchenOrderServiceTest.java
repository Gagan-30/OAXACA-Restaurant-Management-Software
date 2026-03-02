package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.Order;
import uk.ac.rhul.cs2810.team28.model.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;

/**
 * Basic unit tests for KitchenOrderService.
 */
class KitchenOrderServiceTest {
	
	private OrderRepository orderRepository;
	  private KitchenOrderService kitchenOrderService;

	  @BeforeEach
	  void setUp() {
	    orderRepository = mock(OrderRepository.class);
	    kitchenOrderService = new KitchenOrderService(orderRepository);
	  }

	  /**
	   * Order id cannot be null.
	   */
	  @Test
	  void validateOrderIsPending_nullId_throwsException() {
	    assertThrows(IllegalArgumentException.class, () -> {
	      kitchenOrderService.validateOrderIsPending(null);
	    });
	  }
	  
	  /**
	   * Order must exist.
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
	   * Order must be in PENDING state.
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
}
