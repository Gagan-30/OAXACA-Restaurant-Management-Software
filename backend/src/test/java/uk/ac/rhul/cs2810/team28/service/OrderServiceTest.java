package uk.ac.rhul.cs2810.team28.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.OrderService;
import uk.ac.rhul.cs2810.team28.service.order.OrderValidationService;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;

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
	  
	  /**
	   * Tests that calculateTotalOrderPrice sets order reference on each item.
	   */
	  @Test
	  void calculateTotalOrderPrice_setsOrderReferenceOnItem() {
	    Order order = new Order();

	    MenuItem menuItem = new MenuItem("Wrap", 6.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem = new OrderItem();
	    orderItem.setMenuItem(menuItem);
	    orderItem.setQuantity(2);

	    order.addOrderItem(orderItem);

	    when(orderRepository.save(order)).thenReturn(order);

	    orderService.calculateTotalOrderPrice(order);

	    assertEquals(order, orderItem.getOrder());
	  }

	  /**
	   * Tests that calculateTotalOrderPrice works when order has a user.
	   */
	  @Test
	  void calculateTotalOrderPrice_withUser_sendsNotifications() {
	    Order order = new Order();
	    uk.ac.rhul.cs2810.team28.model.user.User user =
	        new uk.ac.rhul.cs2810.team28.model.user.User();
	    ReflectionTestUtils.setField(user, "id", 1L);
	    order.setUser(user);

	    MenuItem menuItem = new MenuItem("Rice", 5.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem = new OrderItem();
	    orderItem.setMenuItem(menuItem);
	    orderItem.setQuantity(2);
	    order.addOrderItem(orderItem);

	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = orderService.calculateTotalOrderPrice(order);

	    assertEquals(10.0, result.getTotalPrice());
	    verify(notificationService).notifyOrderCreated(order, 1L);
	    verify(notificationService).notifyNewCustomerOrder(order, 1L);
	  }

	  /**
	   * Tests that addItemsToExistingOrder throws exception if order does not exist.
	   */
	  @Test
	  void addItemsToExistingOrder_orderNotFound_throwsException() {
	    when(orderRepository.findById(99L)).thenReturn(Optional.empty());

	    assertThrows(IllegalArgumentException.class, () -> {
	      orderService.addItemsToExistingOrder(99L, List.of());
	    });
	  }

	  /**
	   * Tests that addItemsToExistingOrder throws exception for invalid order status.
	   */
	  @Test
	  void addItemsToExistingOrder_wrongStatus_throwsException() {
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.READY);

	    when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

	    assertThrows(IllegalArgumentException.class, () -> {
	      orderService.addItemsToExistingOrder(1L, List.of());
	    });
	  }

	  /**
	   * Tests that addItemsToExistingOrder works for ACCEPT_PENDING orders.
	   */
	  @Test
	  void addItemsToExistingOrder_acceptPending_addsItemSuccessfully() {
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.ACCEPT_PENDING);

	    MenuItem menuItem = new MenuItem("Soup", 7.0, MenuCategory.MAIN_COURSE);

	    Map<String, Object> itemData = new HashMap<>();
	    itemData.put("menuItemId", 10L);
	    itemData.put("quantity", 2);

	    when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
	    when(orderValidationService.validateOrderItem(10L, 2)).thenReturn(menuItem);
	    when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    Order result = orderService.addItemsToExistingOrder(1L, List.of(itemData));

	    assertEquals(1, result.getOrderItems().size());
	    assertEquals(14.0, result.getTotalPrice());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Tests that addItemsToExistingOrder works for PENDING orders.
	   */
	  @Test
	  void addItemsToExistingOrder_pending_addsItemSuccessfully() {
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    MenuItem menuItem = new MenuItem("Salad", 4.0, MenuCategory.MAIN_COURSE);

	    Map<String, Object> itemData = new HashMap<>();
	    itemData.put("menuItemId", 11L);
	    itemData.put("quantity", 3);

	    when(orderRepository.findById(2L)).thenReturn(Optional.of(order));
	    when(orderValidationService.validateOrderItem(11L, 3)).thenReturn(menuItem);
	    when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    Order result = orderService.addItemsToExistingOrder(2L, List.of(itemData));

	    assertEquals(1, result.getOrderItems().size());
	    assertEquals(12.0, result.getTotalPrice());
	    assertNotNull(result.getUpdatedAt());
	  }

	  /**
	   * Tests that addItemsToExistingOrder stores special instructions.
	   */
	  @Test
	  void addItemsToExistingOrder_withSpecialInstructions_setsInstructions() {
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    MenuItem menuItem = new MenuItem("Burger", 8.0, MenuCategory.MAIN_COURSE);

	    Map<String, Object> itemData = new HashMap<>();
	    itemData.put("menuItemId", 12L);
	    itemData.put("quantity", 1);
	    itemData.put("specialInstructions", "No onions");

	    when(orderRepository.findById(3L)).thenReturn(Optional.of(order));
	    when(orderValidationService.validateOrderItem(12L, 1)).thenReturn(menuItem);
	    when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    Order result = orderService.addItemsToExistingOrder(3L, List.of(itemData));

	    assertEquals("No onions", result.getOrderItems().get(0).getSpecialInstructions());
	  }

	  /**
	   * Tests that addItemsToExistingOrder can add multiple items.
	   */
	  @Test
	  void addItemsToExistingOrder_multipleItems_correctTotal() {
	    Order order = new Order();
	    order.setOrderStatus(OrderStatus.PENDING);

	    MenuItem item1 = new MenuItem("Pizza", 10.0, MenuCategory.MAIN_COURSE);
	    MenuItem item2 = new MenuItem("Juice", 3.0, MenuCategory.BEVERAGE);

	    Map<String, Object> itemData1 = new HashMap<>();
	    itemData1.put("menuItemId", 20L);
	    itemData1.put("quantity", 2);

	    Map<String, Object> itemData2 = new HashMap<>();
	    itemData2.put("menuItemId", 21L);
	    itemData2.put("quantity", 1);

	    when(orderRepository.findById(4L)).thenReturn(Optional.of(order));
	    when(orderValidationService.validateOrderItem(20L, 2)).thenReturn(item1);
	    when(orderValidationService.validateOrderItem(21L, 1)).thenReturn(item2);
	    when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    Order result = orderService.addItemsToExistingOrder(4L, List.of(itemData1, itemData2));

	    assertEquals(2, result.getOrderItems().size());
	    assertEquals(23.0, result.getTotalPrice());
	  }

	  /**
	   * Tests that calculateTotalOrderPrice works when order has NO user.
	   */
	  @Test
	  void calculateTotalOrderPrice_withoutUser_sendsNotificationsWithNullCreator() {
	    Order order = new Order();
	    order.setUser(null); // No user attached

	    MenuItem menuItem = new MenuItem("Rice", 5.0, MenuCategory.MAIN_COURSE);

	    OrderItem orderItem = new OrderItem();
	    orderItem.setMenuItem(menuItem);
	    orderItem.setQuantity(2);
	    order.addOrderItem(orderItem);

	    when(orderRepository.save(order)).thenReturn(order);

	    Order result = orderService.calculateTotalOrderPrice(order);

	    assertEquals(10.0, result.getTotalPrice());
	    verify(notificationService).notifyOrderCreated(order, null);
	    verify(notificationService).notifyNewCustomerOrder(order, null);
	  }

	  /**
	   * Tests that addItemsToExistingOrder correctly decrements stock and handles exhaustion.
	   */
	  @Test
	  void addItemsToExistingOrder_decrementsStockAndHandlesExhaustion() {
	      Order order = new Order();
	      order.setOrderStatus(OrderStatus.PENDING);
	      
	      // Item 1: Sufficient stock
	      MenuItem item1 = new MenuItem("Pizza", 10.0, MenuCategory.MAIN_COURSE);
	      item1.setQuantity(10);
	      
	      // Item 2: Stock will become 0
	      MenuItem item2 = new MenuItem("Salad", 5.0, MenuCategory.MAIN_COURSE);
	      item2.setQuantity(2);
	      
	      Map<String, Object> data1 = new HashMap<>();
	      data1.put("menuItemId", 100L);
	      data1.put("quantity", 3);
	      
	      Map<String, Object> data2 = new HashMap<>();
	      data2.put("menuItemId", 101L);
	      data2.put("quantity", 2);
	      
	      when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
	      when(orderValidationService.validateOrderItem(100L, 3)).thenReturn(item1);
	      when(orderValidationService.validateOrderItem(101L, 2)).thenReturn(item2);
	      when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
	      
	      orderService.addItemsToExistingOrder(1L, List.of(data1, data2));
	      
	      assertEquals(7, item1.getQuantity());
	      assertTrue(item1.isAvailable());
	      
	      assertEquals(0, item2.getQuantity());
	      assertFalse(item2.isAvailable()); // Branch for newQuantity <= 0
	      
	      verify(menuItemRepository).save(item1);
	      verify(menuItemRepository).save(item2);
	  }

	  /**
	   * Tests that addItemsToExistingOrder skips stock decrement for non-tracked items.
	   */
	  @Test
	  void addItemsToExistingOrder_skipsStockDecrementForNonTrackedItems() {
	      Order order = new Order();
	      order.setOrderStatus(OrderStatus.PENDING);
	      
	      MenuItem item = new MenuItem("Pasta", 12.0, MenuCategory.MAIN_COURSE);
	      item.setQuantity(null); // No tracking
	      
	      Map<String, Object> data = new HashMap<>();
	      data.put("menuItemId", 200L);
	      data.put("quantity", 5);
	      
	      when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
	      when(orderValidationService.validateOrderItem(200L, 5)).thenReturn(item);
	      when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
	      
	      orderService.addItemsToExistingOrder(1L, List.of(data));
	      
	      assertNotNull(order.getUpdatedAt());
	      // Verify save was NOT called for menuItemRepository as quantity was null
	      verify(menuItemRepository, never()).save(any(MenuItem.class));
	  }
}
