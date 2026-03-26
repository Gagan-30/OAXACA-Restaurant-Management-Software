package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.OrderService;
import uk.ac.rhul.cs2810.team28.service.order.OrderValidationService;

/**
 * Basic unit tests for OrderService.
 */
public class OrderServiceTest {
	
	private OrderRepository orderRepository;
	private MenuItemRepository menuItemRepository;
	private NotificationService notificationService;
	private OrderService orderService;
    private OrderValidationService orderValidationService;

	  @BeforeEach
	  void setUp() {
	    orderRepository = mock(OrderRepository.class);
	    menuItemRepository = mock(MenuItemRepository.class);
	    notificationService = mock(NotificationService.class);
        orderValidationService = mock(OrderValidationService.class);
        orderService =
            new OrderService(orderRepository, menuItemRepository, notificationService, orderValidationService);
	  }

	  /**
	   * Tests that total price is calculated correctly for a single item.
	   */
	  @Test
	  void calculateTotalOrderPrice_singleItem_correctTotal() {

	    Order order = new Order();

	    MenuItem menuItem = new MenuItem("Pizza", 10.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem = new OrderItem();
	    orderItem.setMenuItem(menuItem);
	    orderItem.setQuantity(2); 

	    order.addOrderItem(orderItem);

	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = orderService.calculateTotalOrderPrice(order);

	    assertEquals(20.0, result.getTotalPrice());
	  }
	  
	  /**
	   * Tests that total price is calculated correctly for multiple items.
	   */
	  @Test
	  void calculateTotalOrderPrice_multipleItems_correctTotal() {

	    Order order = new Order();

	    MenuItem item1 = new MenuItem("Burger", 8.0, MenuCategory.MAIN_COURSE);
	    MenuItem item2 = new MenuItem("Fries", 4.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem1 = new OrderItem();
	    orderItem1.setMenuItem(item1);
	    orderItem1.setQuantity(2); 

	    OrderItem orderItem2 = new OrderItem();
	    orderItem2.setMenuItem(item2);
	    orderItem2.setQuantity(3); 

	    order.addOrderItem(orderItem1);
	    order.addOrderItem(orderItem2);

	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = orderService.calculateTotalOrderPrice(order);

	    assertEquals(28.0, result.getTotalPrice()); 
	  }
	  
	  /**
	   * Tests that priceAtOrderTime is set correctly.
	   */
	  @Test
	  void calculateTotalOrderPrice_setsPriceAtOrderTime() {

	    Order order = new Order();

	    MenuItem menuItem = new MenuItem("Pasta", 12.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem = new OrderItem();
	    orderItem.setMenuItem(menuItem);
	    orderItem.setQuantity(1);

	    order.addOrderItem(orderItem);

	    when(orderRepository.save(order)).thenReturn(order);

	    orderService.calculateTotalOrderPrice(order);

	    assertEquals(12.0, orderItem.getPriceAtOrderTime());
	  }
	  
}
