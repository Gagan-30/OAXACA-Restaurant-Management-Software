package uk.ac.rhul.cs2810.team28.controller.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.KitchenOrderService;
import uk.ac.rhul.cs2810.team28.service.order.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

	@Mock private OrderRepository orderRepository;
	@Mock private MenuItemRepository menuItemRepository;
	@Mock private UserRepository userRepository;
	@Mock private TableRepository tableRepository;
	@Mock private OrderService orderService;
	@Mock private NotificationService notificationService;
	@Mock private KitchenOrderService kitchenOrderService;
	@Mock private Authentication authentication;

	@InjectMocks
	private OrderController orderController;

	private Order testOrder;
	private User testUser;
	private MenuItem testMenuItem;
	private OrderItem testOrderItem;
	private RestaurantTable testTable;

	@BeforeEach
	void setUp() {
		testUser = new User();
		ReflectionTestUtils.setField(testUser, "id", 1L);
		testUser.setUsername("testuser");
		testUser.setSalesCount(0);
		testUser.setTotalRevenue(0.0);
		testUser.setTotalProfit(0.0);

		testTable = new RestaurantTable();
		testTable.setTableNumber(5);
		testTable.setCapacity(4);

		testOrder = new Order();
		ReflectionTestUtils.setField(testOrder, "id", 100L);
		testOrder.setTableNumber(5);
		testOrder.setOrderStatus(OrderStatus.PENDING);
		testOrder.setUser(testUser);
		testOrder.setTotalPrice(15.0); // Pre-set for profit calculations

		testMenuItem = new MenuItem();
		ReflectionTestUtils.setField(testMenuItem, "id", 10L);
		testMenuItem.setPrice(15.0);
		testMenuItem.setUnitCostPrice(5.0);
		testMenuItem.setTotalQuantitySold(0);
		testMenuItem.setTotalProfitRealized(0.0);

		testOrderItem = new OrderItem();
		ReflectionTestUtils.setField(testOrderItem, "id", 1L);
		testOrderItem.setMenuItem(testMenuItem);
		testOrderItem.setItemStatus(OrderItemStatus.PENDING);
		testOrderItem.setPriceAtOrderTime(15.0);
		testOrderItem.setCostPriceAtOrderTime(5.0);
		testOrderItem.setQuantity(1);

		testOrder.addOrderItem(testOrderItem);
	}

	// ==========================================
	// GET MAPPINGS
	// ==========================================

	@Test
	void getOrders_WithoutStatus_ReturnsAll() {
		when(orderRepository.findAll()).thenReturn(List.of(testOrder));
		List<Order> result = orderController.getOrders(null);
		assertEquals(1, result.size());
	}

	@Test
	void getOrders_WithStatus_ReturnsFiltered() {
		when(orderRepository.findByOrderStatus(OrderStatus.PENDING)).thenReturn(List.of(testOrder));
		List<Order> result = orderController.getOrders(OrderStatus.PENDING);
		assertEquals(1, result.size());
	}

	@Test
	void getCancelledOrders_ReturnsCancelled() {
		when(orderRepository.findByOrderStatus(OrderStatus.CANCELLED)).thenReturn(List.of(testOrder));
		List<Order> result = orderController.getCancelledOrders();
		assertEquals(1, result.size());
	}

	@Test
	void getCustomerOrders_WithTableNumber() {
		when(orderRepository.findAll()).thenReturn(List.of(testOrder));
		List<Order> result = orderController.getCustomerOrders(5);
		assertEquals(1, result.size());

		List<Order> emptyResult = orderController.getCustomerOrders(99);
		assertTrue(emptyResult.isEmpty());
	}

	@Test
	void getCustomerOrders_WithoutTableNumber() {
		when(orderRepository.findAll()).thenReturn(List.of(testOrder));
		List<Order> result = orderController.getCustomerOrders(null);
		assertEquals(1, result.size());
	}

	@Test
	void getOrder_Found() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		ResponseEntity<Order> response = orderController.getOrder(100L);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void getOrder_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		ResponseEntity<Order> response = orderController.getOrder(99L);
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}

	@Test
	void getAllOrderItemsByStatus() {
		when(orderRepository.findAll()).thenReturn(List.of(testOrder));
		List<OrderItem> items = orderController.getAllOrderItemsByStatus(OrderItemStatus.PENDING);
		assertEquals(1, items.size());
	}

	@Test
	void getCancelledOrderItems() {
		testOrderItem.setItemStatus(OrderItemStatus.CANCELLED);
		when(orderRepository.findAll()).thenReturn(List.of(testOrder));
		List<OrderItem> items = orderController.getCancelledOrderItems();
		assertEquals(1, items.size());
	}

	// ==========================================
	// CREATE / POST MAPPINGS
	// ==========================================

	@Test
	void createOrder_InvalidInput_ReturnsBadRequest() {
		ResponseEntity<Order> response1 = orderController.createOrder(new HashMap<>(), authentication);
		assertEquals(HttpStatus.BAD_REQUEST, response1.getStatusCode());

		Map<String, Object> data = new HashMap<>();
		data.put("tableNumber", 5);
		data.put("items", new ArrayList<>());
		ResponseEntity<Order> response2 = orderController.createOrder(data, authentication);
		assertEquals(HttpStatus.BAD_REQUEST, response2.getStatusCode());
	}

	@Test
	void createOrder_TableNotFound() {
		Map<String, Object> data = new HashMap<>();
		data.put("tableNumber", 99);
		data.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));
		when(tableRepository.findByTableNumber(99)).thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> orderController.createOrder(data, authentication));
	}

	@Test
	void createOrder_TableCapacityExceeded_ReturnsBadRequest() {
		Map<String, Object> data = new HashMap<>();
		data.put("tableNumber", 5);
		data.put("guestCount", 10); // Exceeds capacity of 4
		data.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));
		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));

		ResponseEntity<Order> response = orderController.createOrder(data, authentication);
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}

	@Test
	void createOrder_MenuItemNotFound() {
		Map<String, Object> data = new HashMap<>();
		data.put("tableNumber", 5);
		data.put("items", List.of(Map.of("menuItemId", 99, "quantity", 2)));

		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
		when(menuItemRepository.findById(99L)).thenReturn(Optional.empty());

		assertEquals(HttpStatus.BAD_REQUEST, orderController.createOrder(data, authentication).getStatusCode());
	}

	@Test
	void createOrder_InvalidQuantity() {
		Map<String, Object> data = new HashMap<>();
		data.put("tableNumber", 5);
		data.put("items", List.of(Map.of("menuItemId", 10, "quantity", 0)));

		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
		when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));

		assertEquals(HttpStatus.BAD_REQUEST, orderController.createOrder(data, authentication).getStatusCode());
	}

	@Test
	void createOrder_ValidInput_CreatesSuccessfully() {
		testMenuItem.setQuantity(10); // Branch: quantity != null and decrements

		Map<String, Object> orderData = new HashMap<>();
		orderData.put("tableNumber", 5);
		orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));

		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authentication.getName()).thenReturn("testuser");
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
		when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
		when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
		when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.createOrder(orderData, authentication);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(8, testMenuItem.getQuantity()); // 10 - 2 = 8
		verify(tableRepository, times(1)).save(testTable);
	}

	@Test
	void createOrder_MenuItemDepleted_SetsUnavailable() {
		testMenuItem.setQuantity(1); // Only 1 left

		Map<String, Object> orderData = new HashMap<>();
		orderData.put("tableNumber", 5);
		orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2))); // Buying 2

		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authentication.getName()).thenReturn("testuser");
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
		when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
		when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
		when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.createOrder(orderData, authentication);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(0, testMenuItem.getQuantity()); // Math.max(0, 1 - 2)
		assertFalse(testMenuItem.isAvailable()); // Should be forced to false
	}

	@Test
	void createOrder_SystemUserFallback() {
		Map<String, Object> orderData = new HashMap<>();
		orderData.put("tableNumber", 5);
		orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));

		when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
		when(userRepository.findByUsername("waiter")).thenReturn(Optional.empty()); // Force fallback 1
		when(userRepository.findAll()).thenReturn(Collections.emptyList());         // Force fallback 2
		when(userRepository.save(any(User.class))).thenReturn(testUser);            // Create system user
		when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
		when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
		when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.createOrder(orderData, null);
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
	}

    @Test
    void createOrder_AnonymousUserFallback() {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("tableNumber", 5);
        orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));

        when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("anonymousUser");
        when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(testUser));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
        when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        ResponseEntity<Order> response = orderController.createOrder(orderData, authentication);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void createOrder_TableCapacityNull() {
        testTable.setCapacity(null);
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("tableNumber", 5);
        orderData.put("guestCount", 10);
        orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));

        when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
        when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(testUser));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
        when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        ResponseEntity<Order> response = orderController.createOrder(orderData, null);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void createOrder_VariousInvalidInputs() {
        // tableNumber <= 0
        Map<String, Object> data1 = Map.of("tableNumber", 0, "items", List.of(Map.of("menuItemId", 10, "quantity", 1)));
        assertEquals(HttpStatus.BAD_REQUEST, orderController.createOrder(data1, null).getStatusCode());

        // items is null
        Map<String, Object> data2 = new HashMap<>();
        data2.put("tableNumber", 5);
        data2.put("items", null);
        assertEquals(HttpStatus.BAD_REQUEST, orderController.createOrder(data2, null).getStatusCode());
    }

	// ==========================================
	// UPDATE / PUT MAPPINGS
	// ==========================================

	@Test
	void updateOrder_Found() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.updateOrder(100L, testOrder, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(notificationService).notifyOrderStatusChanged(eq(testOrder), anyString(), any());
	}

	@Test
	void updateOrder_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		ResponseEntity<Order> response = orderController.updateOrder(99L, testOrder, authentication);
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}

	@Test
	void updateOrderItemStatus_Success() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Void> response = orderController.updateOrderItemStatus(100L, 1L, OrderItemStatus.IN_PROGRESS, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(notificationService).notifyKitchenUpdate(any(), anyString(), any());
	}

	@Test
	void updateOrderItemStatus_OrderNotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.updateOrderItemStatus(99L, 1L, OrderItemStatus.IN_PROGRESS, authentication).getStatusCode());
	}

	@Test
	void updateOrderItemStatus_ItemNotFound() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		assertEquals(HttpStatus.NOT_FOUND, orderController.updateOrderItemStatus(100L, 99L, OrderItemStatus.IN_PROGRESS, authentication).getStatusCode());
	}

	@Test
	void updateOrderItemStatus_NullMenuItem() {
		testOrderItem.setMenuItem(null);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);
		assertEquals(HttpStatus.OK, orderController.updateOrderItemStatus(100L, 1L, OrderItemStatus.IN_PROGRESS, authentication).getStatusCode());
	}

	@Test
	void acceptOrderByWaiter_Success() {
		testOrder.setOrderStatus(OrderStatus.ACCEPT_PENDING);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.acceptOrderByWaiter(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void acceptOrderByWaiter_WrongStatus() {
		testOrder.setOrderStatus(OrderStatus.READY);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		ResponseEntity<Order> response = orderController.acceptOrderByWaiter(100L, authentication);
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}

	@Test
	void acceptOrderByWaiter_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.acceptOrderByWaiter(99L, authentication).getStatusCode());
	}

	@Test
	void markOrderPickedUpByWaiter_Success() {
		testOrder.setOrderStatus(OrderStatus.READY);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderPickedUpByWaiter(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void markOrderPickedUpByWaiter_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.markOrderPickedUpByWaiter(99L, authentication).getStatusCode());
	}

	@Test
	void markOrderPickedUpByWaiter_WrongStatus() {
		testOrder.setOrderStatus(OrderStatus.PENDING);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.markOrderPickedUpByWaiter(100L, authentication).getStatusCode());
	}

	@Test
	void markOrderDeliveredByWaiter_Success() {
		testOrder.setOrderStatus(OrderStatus.READY);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderDeliveredByWaiter(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void markOrderDeliveredByWaiter_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.markOrderDeliveredByWaiter(99L, authentication).getStatusCode());
	}

	@Test
	void markOrderDeliveredByWaiter_WrongStatus() {
		testOrder.setOrderStatus(OrderStatus.PENDING);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.markOrderDeliveredByWaiter(100L, authentication).getStatusCode());
	}

	@Test
	void requestRedoByWaiter_Success() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.requestRedoByWaiter(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void requestRedoByWaiter_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.requestRedoByWaiter(99L, authentication).getStatusCode());
	}

	@Test
	void requestRedoByWaiter_WithCancelledItem() {
		testOrderItem.setItemStatus(OrderItemStatus.CANCELLED);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		assertEquals(HttpStatus.OK, orderController.requestRedoByWaiter(100L, authentication).getStatusCode());
		assertEquals(OrderItemStatus.CANCELLED, testOrderItem.getItemStatus());
	}

	@Test
	void confirmOrderByKitchen_Success() {
		testOrder.setOrderStatus(OrderStatus.PENDING);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.confirmOrderByKitchen(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void confirmOrderByKitchen_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.confirmOrderByKitchen(99L, authentication).getStatusCode());
	}

	@Test
	void confirmOrderByKitchen_WrongStatus() {
		testOrder.setOrderStatus(OrderStatus.READY);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.confirmOrderByKitchen(100L, authentication).getStatusCode());
	}

	@Test
	void markOrderReadyByKitchen_Success() {
		when(kitchenOrderService.markOrderReady(eq(100L), any())).thenReturn(testOrder);
		ResponseEntity<Order> response = orderController.markOrderReadyByKitchen(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void markOrderReadyByKitchen_IllegalArgumentException() {
		when(kitchenOrderService.markOrderReady(eq(100L), any())).thenThrow(new IllegalArgumentException("Invalid"));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.markOrderReadyByKitchen(100L, authentication).getStatusCode());
	}

	@Test
	void rejectOrderByKitchen_Success() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.rejectOrderByKitchen(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void rejectOrderByKitchen_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.rejectOrderByKitchen(99L, authentication).getStatusCode());
	}

	// ==========================================
	// MARK AS SERVED & PROFIT CALCULATION TESTS
	// ==========================================

	@Test
	void markOrderAsServed_Success_UpdatesProfitsAndQuantities() {
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderAsServed(100L, authentication);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		// Verify User Metrics
		assertEquals(1, testUser.getSalesCount());
		assertEquals(15.0, testUser.getTotalRevenue());
		assertEquals(10.0, testUser.getTotalProfit()); // (15 price - 5 cost) * 1 qty
		verify(userRepository).save(testUser);

		// Verify MenuItem Metrics
		assertEquals(1, testMenuItem.getTotalQuantitySold());
		assertEquals(10.0, testMenuItem.getTotalProfitRealized());
		verify(menuItemRepository).save(testMenuItem);
	}

	@Test
	void markOrderAsServed_NullPriceAndCostValues_HandledGracefully() {
		// Set all pricing values to null to ensure the ternary operators handle them safely
		testOrderItem.setPriceAtOrderTime(null);
		testOrderItem.setCostPriceAtOrderTime(null);
		testOrderItem.setQuantity(null);
		testOrder.setTotalPrice(0.0);

		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderAsServed(100L, authentication);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(0.0, testUser.getTotalProfit()); // Should default to 0
	}

	@Test
	void markOrderAsServed_NullUserOrNullMenuItem_HandledGracefully() {
		testOrder.setUser(null);
		testOrderItem.setMenuItem(null);

		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderAsServed(100L, authentication);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(userRepository, never()).save(any(User.class));
		verify(menuItemRepository, never()).save(any(MenuItem.class));
	}

	@Test
	void markOrderAsServed_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.markOrderAsServed(99L, authentication).getStatusCode());
	}

	// ==========================================
	// RESTORE & ADD ITEMS TESTS
	// ==========================================

	@Test
	void restoreCancelledOrder_Success() {
		testOrder.setOrderStatus(OrderStatus.CANCELLED);
		testOrderItem.setItemStatus(OrderItemStatus.CANCELLED);

		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.restoreCancelledOrder(100L, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void restoreCancelledOrder_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertEquals(HttpStatus.NOT_FOUND, orderController.restoreCancelledOrder(99L, authentication).getStatusCode());
	}

	@Test
	void restoreCancelledOrder_NotCancelled_AndItemsNotCancelled() {
		testOrder.setOrderStatus(OrderStatus.PENDING);
		testOrderItem.setItemStatus(OrderItemStatus.PENDING);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.restoreCancelledOrder(100L, authentication).getStatusCode());
	}

	@Test
	void restoreCancelledOrder_NotCancelled_ButAllItemsCancelled() {
		testOrder.setOrderStatus(OrderStatus.PENDING);
		testOrderItem.setItemStatus(OrderItemStatus.CANCELLED);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);
		assertEquals(HttpStatus.OK, orderController.restoreCancelledOrder(100L, authentication).getStatusCode());
	}

	@Test
	void addItemsToExistingOrder_Success() {
		Map<String, Object> requestBody = new HashMap<>();
		requestBody.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));
		when(orderService.addItemsToExistingOrder(eq(100L), any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.addItemsToExistingOrder(100L, requestBody, authentication);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void addItemsToExistingOrder_NullItems_BadRequest() {
		ResponseEntity<Order> response1 = orderController.addItemsToExistingOrder(100L, new HashMap<>(), authentication);
		assertEquals(HttpStatus.BAD_REQUEST, response1.getStatusCode());

        Map<String, Object> body2 = new HashMap<>();
        body2.put("items", new ArrayList<>());
        ResponseEntity<Order> response2 = orderController.addItemsToExistingOrder(100L, body2, authentication);
        assertEquals(HttpStatus.BAD_REQUEST, response2.getStatusCode());
	}

	@Test
	void addItemsToExistingOrder_ExceptionThrown() {
		Map<String, Object> body = new HashMap<>();
		body.put("items", List.of(Map.of("menuItemId", 10)));
		when(orderService.addItemsToExistingOrder(eq(100L), any())).thenThrow(new RuntimeException("Database Error"));
		assertEquals(HttpStatus.BAD_REQUEST, orderController.addItemsToExistingOrder(100L, body, authentication).getStatusCode());
	}

	// ==========================================
	// DELETE MAPPINGS
	// ==========================================

	@Test
	void deleteOrder_Exists() {
		when(orderRepository.existsById(100L)).thenReturn(true);
		ResponseEntity<Void> response = orderController.deleteOrder(100L);
		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		verify(orderRepository).deleteById(100L);
	}

	@Test
	void deleteOrder_NotFound() {
		when(orderRepository.existsById(99L)).thenReturn(false);
		ResponseEntity<Void> response = orderController.deleteOrder(99L);
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}

	// ==========================================
	// HELPER / LAMBDA COVERAGE TESTS
	// ==========================================

	@Test
	void getCurrentUserId_NullAuthenticationAndUserFallback() {
		testOrder.setUser(null);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		ResponseEntity<Order> response = orderController.markOrderAsServed(100L, null);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(userRepository, never()).save(any(User.class)); // Specific verify to avoid conflict
	}

	@Test
	void getCancelledOrderItems_WithMixedStatuses_HitsBothFilterBranches() {
		Order localOrder = new Order();

		OrderItem cancelledItem = new OrderItem();
		ReflectionTestUtils.setField(cancelledItem, "id", 2L);
		cancelledItem.setItemStatus(OrderItemStatus.CANCELLED);

		OrderItem pendingItem = new OrderItem();
		ReflectionTestUtils.setField(pendingItem, "id", 3L);
		pendingItem.setItemStatus(OrderItemStatus.PENDING);

		localOrder.addOrderItem(cancelledItem);
		localOrder.addOrderItem(pendingItem);

		when(orderRepository.findAll()).thenReturn(List.of(localOrder));

		List<OrderItem> result = orderController.getCancelledOrderItems();
		assertEquals(1, result.size());
		assertEquals(OrderItemStatus.CANCELLED, result.get(0).getItemStatus());
	}

	@Test
	void getAllOrderItemsByStatus_WithMixedStatuses_HitsBothFilterBranches() {
		Order localOrder = new Order();

		OrderItem pendingItem = new OrderItem();
		ReflectionTestUtils.setField(pendingItem, "id", 4L);
		pendingItem.setItemStatus(OrderItemStatus.PENDING);

		OrderItem inProgressItem = new OrderItem();
		ReflectionTestUtils.setField(inProgressItem, "id", 5L);
		inProgressItem.setItemStatus(OrderItemStatus.IN_PROGRESS);

		localOrder.addOrderItem(pendingItem);
		localOrder.addOrderItem(inProgressItem);

		when(orderRepository.findAll()).thenReturn(List.of(localOrder));

		List<OrderItem> result = orderController.getAllOrderItemsByStatus(OrderItemStatus.PENDING);
		assertEquals(1, result.size());
		assertEquals(OrderItemStatus.PENDING, result.get(0).getItemStatus());
	}

	@Test
	void getCurrentUserId_FullyAuthenticatedUser_HitsMapLambda() {
		testOrder.setOrderStatus(OrderStatus.ACCEPT_PENDING);

		when(authentication.getName()).thenReturn("testuser");
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		orderController.acceptOrderByWaiter(100L, authentication);

		verify(userRepository).findByUsername("testuser");
	}

	@Test
	void getCurrentUserId_AuthenticationNameIsNull_HitsNullBranch() {
		testOrder.setOrderStatus(OrderStatus.ACCEPT_PENDING);

		when(authentication.getName()).thenReturn(null);

		when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
		when(orderRepository.save(any())).thenReturn(testOrder);

		orderController.acceptOrderByWaiter(100L, authentication);

		verify(userRepository, never()).findByUsername(anyString());
	}
@Test
void getCustomerOrders_WithNullTableNumberInOrder() {
Order nullTableOrder = new Order();
nullTableOrder.setTableNumber(null);
when(orderRepository.findAll()).thenReturn(List.of(nullTableOrder, testOrder));

List<Order> result = orderController.getCustomerOrders(5);
assertEquals(1, result.size());
}

@Test
void saveOrderAndUpdateTable_NullTableNumber() {
testOrder.setTableNumber(null);
when(orderRepository.save(any())).thenReturn(testOrder);

ReflectionTestUtils.invokeMethod(orderController, "saveOrderAndUpdateTable", testOrder);
verify(tableRepository, never()).findByTableNumber(anyInt());
}

@Test
void createOrder_MenuItemQuantityIsNull() {
testMenuItem.setQuantity(null);
Map<String, Object> orderData = new HashMap<>();
orderData.put("tableNumber", 5);
orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 2)));

when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(testUser));
when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

orderController.createOrder(orderData, null);
verify(menuItemRepository, never()).save(any(MenuItem.class));
}

@Test
void createOrder_StringTableNumberAndGuestCount() {
testMenuItem.setQuantity(10);
Map<String, Object> orderData = new HashMap<>();
orderData.put("tableNumber", "5");
orderData.put("items", List.of(Map.of("menuItemId", "10", "quantity", "2")));

when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(testUser));
when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));
when(orderService.calculateTotalOrderPrice(any(Order.class))).thenReturn(testOrder);
when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

ResponseEntity<Order> response = orderController.createOrder(orderData, null);
assertEquals(HttpStatus.CREATED, response.getStatusCode());
}

    @Test
    void createOrder_UnavailableMenuItem_BadRequest() {
        testMenuItem.setAvailable(false);
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("tableNumber", 5);
        orderData.put("items", List.of(Map.of("menuItemId", 10, "quantity", 1)));

        when(tableRepository.findByTableNumber(5)).thenReturn(Optional.of(testTable));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(testMenuItem));

        assertEquals(HttpStatus.BAD_REQUEST, orderController.createOrder(orderData, null).getStatusCode());
    }
}
