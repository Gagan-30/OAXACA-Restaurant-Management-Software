package uk.ac.rhul.cs2810.team28.controller.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.KitchenOrderService;
import uk.ac.rhul.cs2810.team28.service.order.OrderService;

/**
 * Basic unit tests for OrderController.
 */
public class OrderControllerTest {
	
	 private OrderRepository orderRepository;
	  private MenuItemRepository menuItemRepository;
	  private UserRepository userRepository;
	  private TableRepository tableRepository;
	  private OrderService orderService;
	  private NotificationService notificationService;
	  private KitchenOrderService kitchenOrderService;
	  private OrderController orderController;

	  @BeforeEach
	  void setUp() {
	    orderRepository = mock(OrderRepository.class);
	    menuItemRepository = mock(MenuItemRepository.class);
	    userRepository = mock(UserRepository.class);
	    tableRepository = mock(TableRepository.class);
	    orderService = mock(OrderService.class);
	    notificationService = mock(NotificationService.class);
	    kitchenOrderService = mock(KitchenOrderService.class);

	    orderController = new OrderController(
	        orderRepository,
	        menuItemRepository,
	        userRepository,
	        orderService,
	        tableRepository,
	        notificationService,
	        kitchenOrderService
	    );
	  }

	  /**
	   * Tests that serving an order increments the user's sales count.
	   */
	  @Test
	  void markOrderAsServed_incrementsSalesCount() {
	      Long orderId = 1L;

	      Authentication authentication = mock(Authentication.class);

	      User user = new User();
	      user.setSalesCount(2);

	      Order order = new Order();
	      order.setUser(user);
	      order.setOrderStatus(OrderStatus.READY);

	      when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
	      when(orderRepository.save(order)).thenReturn(order);
	      when(userRepository.save(user)).thenReturn(user);

	      ResponseEntity<Order> response =
	          orderController.markOrderAsServed(orderId, authentication);

	      assertEquals(200, response.getStatusCode().value());
	      assertEquals(OrderStatus.SERVED, response.getBody().getOrderStatus());
	      assertEquals(3, user.getSalesCount());
	  }
	  /**
	   * Tests that markOrderAsServed returns 404 when order does not exist.
	   */
	  @Test
	  void markOrderAsServed_orderNotFound_returnsNotFound() {
	      Long orderId = 2L;

	      Authentication authentication = mock(Authentication.class);

	      when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

	      ResponseEntity<Order> response =
	          orderController.markOrderAsServed(orderId, authentication);

	      assertEquals(404, response.getStatusCode().value());
	  }
}

