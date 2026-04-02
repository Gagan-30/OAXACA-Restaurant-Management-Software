package uk.ac.rhul.cs2810.team28.controller.order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.transaction.Transactional;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.KitchenOrderService;
import uk.ac.rhul.cs2810.team28.service.order.OrderService;

/**
 * Rest controller for an Order and OrderItems.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderRepository orderRepository;
  private final MenuItemRepository menuItemRepository;
  private final UserRepository userRepository;
  private final TableRepository tableRepository;
  private final OrderService orderService;
  private final NotificationService notificationService;
  private final KitchenOrderService kitchenOrderService;

  /**
   * Constructor for OrderController.
   * 
   * @param orderRepository     The order repository.
   * @param menuItemRepository  The menu item repository.
   * @param userRepository      The user repository.
   * @param orderService        The order service.
   * @param tableRepository     The table repository.
   * @param notificationService The notification service.
   * @param kitchenOrderService The kitchen order service.
   */
  public OrderController(
      OrderRepository orderRepository,
      MenuItemRepository menuItemRepository,
      UserRepository userRepository,
      OrderService orderService,
      TableRepository tableRepository,
      NotificationService notificationService, KitchenOrderService kitchenOrderService) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
    this.userRepository = userRepository;
    this.orderService = orderService;
    this.tableRepository = tableRepository;
    this.notificationService = notificationService;
    this.kitchenOrderService = kitchenOrderService;
  }

  /**
   * Gets the current user ID from the authentication object.
   * 
   * @param authentication The authentication object.
   * @return The current user ID.
   */
  private Long getCurrentUserId(Authentication authentication) {
    if (authentication == null || authentication.getName() == null)
      return null;
    return userRepository.findByUsername(authentication.getName())
        .map(u -> u.getId())
        .orElse(null);
  }

  /**
   * GET /orders 
   * Fetches a list of all orders currently in the system.
   * Can optionally be filtered by the order's status.
   *
   * @param status string mapped to OrderStatus of the order to filter by. (OPTIONAL)
   * @return A list of all Order objects, or filtered by status if provided.
   */
  @GetMapping
  public List<Order> getOrders(
      @RequestParam(name = "status", required = false) OrderStatus status) {

    // If status is not provided, keep current behaviour. It will return
    // all orders in the list.
    if (status == null) {
      return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
          .collect(Collectors.toList());
    }

    // If status is provided, return filtered list
    return orderRepository.findByOrderStatus(status);
  }

  /**
   * GET /orders/cancelled 
   * Allows cancelled items to be viewed separately from active orders.
   * 
   * @return List of orders that have been cancelled.
   */
  @GetMapping("/cancelled")
  public List<Order> getCancelledOrders() {
    return orderRepository.findByOrderStatus(OrderStatus.CANCELLED);
  }

  /**
   * GET /orders/customer 
   * Fetches a list of all orders.
   * Can optionally be filtered by a table number.
   * 
   * @param tableNumber Int table number to filter by. (OPTIONAL)
   * @return A list of orders, or filtered by the specified table number if provided.
   */
  @GetMapping("/customer")
  public List<Order> getCustomerOrders(@RequestParam(name = "tableNumber", required = false) Integer tableNumber) {
    List<Order> orders = StreamSupport.stream(orderRepository.findAll().spliterator(), false)
        .collect(Collectors.toList());

    if (tableNumber == null) {
      return orders;
    }

    return orders.stream()
        .filter(order -> order.getTableNumber() != null && order.getTableNumber().equals(tableNumber))
        .collect(Collectors.toList());
  }

  /**
   * GET /orders/{orderId} 
   * Fetch a single order by its id.
   *
   * @param orderId Long ID of the order to retrieve
   * @return ResponseEntity containing the Order if found, else a 404 Not Found response
   */
  @GetMapping("/{orderId}")
  public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
    return orderRepository.findById(orderId)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * POST /orders 
   * Creates an order for a given table and assigns a waiter to that table.
   *
   * @param orderData JSON data containing:
   *                  the 'tableNumber',
   *                  the 'guestCount' (1 by default if left null),
   *                  a list of menu 'items' (containing 'menuItemId',
   *                  'quantity' and OPTIONAL 'specialInstructions').
   *                  
   * @param authentication The authentication object.
   * @return ResponseEntity containing the created order if successful,
   *         or a 400 Bad Request error if the order is not possible.
   *                            
   */
  @PostMapping
  @Transactional
  @SuppressWarnings("unchecked")
  public ResponseEntity<Order> createOrder(@RequestBody Map<String, Object> orderData, Authentication authentication) {
    Object tableNumObj = orderData.get("tableNumber");
    final Integer tableNumber = (tableNumObj instanceof Number)
        ? Integer.valueOf(((Number) tableNumObj).intValue())
        : (tableNumObj != null ? Integer.valueOf(tableNumObj.toString()) : null);

    Object guestCountObj = orderData.get("guestCount");
    final Integer guestCount = (guestCountObj instanceof Number)
        ? Integer.valueOf(((Number) guestCountObj).intValue())
        : (guestCountObj != null ? Integer.valueOf(guestCountObj.toString()) : 1);

    List<Map<String, Object>> menuItems = (List<Map<String, Object>>) orderData.get("items");

    if (tableNumber == null || tableNumber.intValue() <= 0 || menuItems == null || menuItems.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }

    // Find the table
    RestaurantTable table = tableRepository.findByTableNumber(tableNumber)
        .orElseThrow(() -> new IllegalArgumentException("Table not found: " + tableNumber));

    if (table.getCapacity() != null && guestCount > table.getCapacity()) {
      return ResponseEntity.badRequest()
          .header("Error-Message", "Table capacity exceeded (Max: " + table.getCapacity() + ")").build();
    }

    Order order = new Order();
    order.setTableNumber(tableNumber);
    order.setTable(table);
    order.setGuestCount(guestCount);
    order.setOrderStatus(OrderStatus.ACCEPT_PENDING);
    order.setCreatedAt(LocalDateTime.now());
    order.setUpdatedAt(LocalDateTime.now());

    User assignedUser = null;
    User authenticatedUser = null;

    if (authentication != null
        && authentication.isAuthenticated()
        && authentication.getName() != null
        && !"anonymousUser".equals(authentication.getName())) {
      authenticatedUser = userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    // Determine the user to attribute the order to:
    // 1. If a WAITER is logged in, attribute to them.
    // 2. Otherwise, if the table has an assigned waiter, attribute to that waiter.
    // 3. Otherwise, if an ADMIN/MANAGER is logged in, attribute to them.
    if (authenticatedUser != null && "WAITER".equalsIgnoreCase(authenticatedUser.getRole())) {
      assignedUser = authenticatedUser;
    } else if (table.getAssignedWaiter() != null) {
      assignedUser = table.getAssignedWaiter();
    } else if (authenticatedUser != null) {
      assignedUser = authenticatedUser;
    }

    if (assignedUser == null) {
      assignedUser = userRepository.findByUsername("waiter").orElse(null);
    }

    if (assignedUser == null) {
      assignedUser = StreamSupport.stream(userRepository.findAll().spliterator(), false)
          .findFirst()
          .orElse(null);
    }

    if (assignedUser == null) {
      User systemUser = new User();
      systemUser.setName("System Waiter");
      systemUser.setUsername("system_waiter");
      systemUser.setPassword("password");
      systemUser.setRole("WAITER");
      assignedUser = userRepository.save(systemUser);
    }

    order.setUser(assignedUser);

    for (Map<String, Object> item : menuItems) {
      Long menuItemId = Long.valueOf(item.get("menuItemId").toString());
      int quantity = Integer.parseInt(item.get("quantity").toString());

      MenuItem menuItem = menuItemRepository.findById(menuItemId).orElse(null);
      if (menuItem == null || quantity <= 0 || !menuItem.isAvailable()) {
        return ResponseEntity.badRequest().build();
      }

      OrderItem orderItem = new OrderItem();
      orderItem.setOrder(order);
      orderItem.setMenuItem(menuItem);
      orderItem.setQuantity(quantity);
      // Capture the correct unit cost snapshot. If unitCostPrice is not set or out of sync,
      // we calculate it directly from the bulk price and quantity to ensure accuracy.
      double unitCost = menuItem.getUnitCostPrice();
      if (unitCost <= 0 || (menuItem.getQuantityPerBulk() > 1 && unitCost >= menuItem.getCostPrice())) {
          unitCost = (menuItem.getCostPrice() > 0 && menuItem.getQuantityPerBulk() > 0) 
                     ? menuItem.getCostPrice() / menuItem.getQuantityPerBulk() 
                     : unitCost;
      }
      
      orderItem.setPriceAtOrderTime(menuItem.getSellingPrice());
      orderItem.setCostPriceAtOrderTime(unitCost);
      orderItem.setSpecialInstructions((String) item.getOrDefault("specialInstructions", null));
      orderItem.setItemStatus(OrderItemStatus.PENDING);

      // Decrement source menu item quantity
      if (menuItem.getQuantity() != null) {
        int newQuantity = Math.max(0, menuItem.getQuantity() - quantity);
        menuItem.setQuantity(newQuantity);

        if (newQuantity <= 0) {
          menuItem.setAvailable(false);
        }
        menuItemRepository.save(menuItem);
      }

      order.addOrderItem(orderItem);
    }

    Order savedOrder = orderService.calculateTotalOrderPrice(order);
    savedOrder = saveOrderAndUpdateTable(savedOrder);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
  }

  /**
   * Saves an order and updates the corresponding table status.
   *
   * @param order The order to save to the order repository
   * @return The saved order
   */
  private Order saveOrderAndUpdateTable(Order order) {
    Order saved = orderRepository.save(order);
    if (saved.getTableNumber() != null) {
      tableRepository.findByTableNumber(saved.getTableNumber()).ifPresent(table -> {
        table.updateStatusFromOrder(saved);
        tableRepository.save(table);
      });
    }
    return saved;
  }

  /**
   * PUT /orders/{orderId}
   * Updates the details of an existing order.
   *
   * @param orderId Long ID of the order to update
   * @param updatedOrder The order object containing updated fields
   * @param authentication The authentication object
   * @return ResponseEntity containing the updated order, or 404 if not found
   */
  @PutMapping("/{orderId}")
  public ResponseEntity<Order> updateOrder(@PathVariable Long orderId, @RequestBody Order updatedOrder,
      Authentication authentication) {
    return orderRepository.findById(orderId)
        .map(existing -> {
          existing.setTableNumber(updatedOrder.getTableNumber());
          existing.setOrderStatus(updatedOrder.getOrderStatus());
          existing.setUpdatedAt(LocalDateTime.now());
          Order saved = saveOrderAndUpdateTable(existing);
          notificationService.notifyOrderStatusChanged(saved, "Order updated", getCurrentUserId(authentication));
          return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
  }

  /**
   * DELETE /orders/{orderId}
   * Deletes an order by its ID.
   *
   * @param orderId Long ID of the order to delete
   * @return ResponseEntity with status 204 No Content if deleted, or 404 if not
   *         found
   */
  @DeleteMapping("/{orderId}")
  public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
    if (!orderRepository.existsById(orderId)) {
      return ResponseEntity.notFound().build();
    }
    orderRepository.deleteById(orderId);
    return ResponseEntity.noContent().build();
  }

  /**
   * GET /orders/items
   * Fetches all orders of a specific status at once.
   *
   * @param status String converted to OrderItemStatus to filter the orders by
   * @return List of orders with the specified status
   */
  @GetMapping("/items")
  public List<OrderItem> getAllOrderItemsByStatus(@RequestParam OrderItemStatus status) {
    return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
        .flatMap(order -> order.getOrderItems().stream())
        .filter(item -> item.getItemStatus() == status)
        .collect(Collectors.toList());
  }

  /**
   * GET/orders/items/cancelled
   * Fetches cancelled items to be viewed separately from other item status.
   * 
   * @return list of all cancelled OrderItem
   */
  @GetMapping("/items/cancelled")
  public List<OrderItem> getCancelledOrderItems() {
    return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
        .flatMap(order -> order.getOrderItems().stream())
        .filter(item -> item.getItemStatus() == OrderItemStatus.CANCELLED)
        .collect(Collectors.toList());
  }

  /**
   * PUT /orders/{id}/status 
   * Updates order status.
   *
   * @param orderId Long id of the order status being updated
   * @param itemId  Long id of the item status being updated
   * @param status  string converted to OrderItemStatus to update it to
   * @param authentication The authentication object
   * @return ResponseEntity confirming the update, or 404 if the order is not found
   */
  @PutMapping("/{orderId}/items/{itemId}/status")
  public ResponseEntity<Void> updateOrderItemStatus(
      @PathVariable Long orderId,
      @PathVariable Long itemId,
      @RequestParam OrderItemStatus status,
      Authentication authentication) {

    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null)
      return ResponseEntity.notFound().build();

    OrderItem orderItem = order.getOrderItems().stream()
        .filter(item -> item.getId().equals(itemId))
        .findFirst().orElse(null);

    if (orderItem == null)
      return ResponseEntity.notFound().build();

    orderItem.setItemStatus(status);
    order.setUpdatedAt(LocalDateTime.now());

    Order saved = orderRepository.save(order); // Saves both order and items

    String itemName = orderItem.getMenuItem() != null ? orderItem.getMenuItem().getName() : "menu item";
    String message = "Order " + orderId + " - " + itemName + " is now " + status;

    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyKitchenUpdate(saved, message, currentUserId);

    return ResponseEntity.ok().build();
  }

  /**
   * PUT /orders/{orderId}/waiter/accept 
   * Allows the waiter to mark an order as PENDING when they have accepted the order.
   * Only orders that are ACCEPT_PENDING can be accepted.
   * 
   * @param orderId Long id of the order status being updated
   * @param authentication The authentication object.
   * @return ResponseEntity containing the updated order, or 404 if not found, or 400 if order status is not ACCEPT_PENDING
   */
  @PutMapping("/{orderId}/waiter/accept")
  public ResponseEntity<Order> acceptOrderByWaiter(@PathVariable Long orderId, Authentication authentication) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    if (order.getOrderStatus() != OrderStatus.ACCEPT_PENDING) {
      return ResponseEntity.badRequest().build();
    }

    order.setOrderStatus(OrderStatus.PENDING);
    order.setConfirmedByWaiterAt(LocalDateTime.now());
    order.setUpdatedAt(LocalDateTime.now());
    Order saved = orderRepository.save(order);
    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyOrderStatusChanged(saved, "Waiter accepted order", currentUserId);
    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/waiter/picked-up
   * Allows the waiter to mark an order as picked up when the order is ready to be served.
   * Only orders that are READY or REDONE can be picked up.
   *
   * @param orderId Long ID of the order being picked up
   * @param authentication The authentication object
   * @return the updated Order object, or a 404 if order not found, or 400 if the order's status isn't READY or REDONE
   */
  @PutMapping("/{orderId}/waiter/picked-up")
  public ResponseEntity<Order> markOrderPickedUpByWaiter(@PathVariable Long orderId, Authentication authentication) {

    // Find the order
    Order order = orderRepository.findById(orderId).orElse(null);

    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    // Only orders that are READY or REDONE can be picked up
    if (order.getOrderStatus() != OrderStatus.READY
        && order.getOrderStatus() != OrderStatus.REDONE) {
      return ResponseEntity.badRequest().build();
    }

    // Mark order as picked up
    order.setPickedUp(true);

    // Update timestamp
    order.setUpdatedAt(LocalDateTime.now());

    // Save order
    Order saved = orderRepository.save(order);

    Long currentUserId = getCurrentUserId(authentication);

    // Send a notification to the order's assigned waiter (or order owner) so it
    // appears in their notification tray
    notificationService.notifyOrderStatusChanged(saved, "Picked up by waiter", currentUserId);

    // Send notification to kitchen staff that the order has been picked up for
    // delivery
    notificationService.notifyKitchenStaff(saved, "Order " + orderId + " has been picked up for delivery.",
        currentUserId);

    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/waiter/deliver
   * Allows the waiter to mark an order as delivered when the order has been served.
   * Only orders that are READY or REDONE can be picked up.
   * 
   * @param orderId Long id of the order status being delivered
   * @param authentication The authentication object.
   * @return the updated Order object, or a 404 if order not found, or 400 if the order's status isn't READY or REDONE
   */
  @PutMapping("/{orderId}/waiter/deliver")
  public ResponseEntity<Order> markOrderDeliveredByWaiter(@PathVariable Long orderId, Authentication authentication) {

    // Find the order
    Order order = orderRepository.findById(orderId).orElse(null);

    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    // Only orders that are READY or REDONE can be delivered
    if (order.getOrderStatus() != OrderStatus.READY
        && order.getOrderStatus() != OrderStatus.REDONE) {
      return ResponseEntity.badRequest().build();
    }

    // Mark order as served
    order.served();

    // Update timestamp
    order.setUpdatedAt(LocalDateTime.now());

    // Save order
    Order saved = orderRepository.save(order);

    Long currentUserId = getCurrentUserId(authentication);

    // Notify waiter/customer that the order has been delivered
    notificationService.notifyOrderDelivered(saved, "Order delivered to customer", currentUserId);

    // Notify kitchen staff that the order has been picked up for delivery
    notificationService.notifyKitchenStaff(saved, "Order " + orderId + " has been picked up for delivery.",
        currentUserId);

    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/waiter/redo
   * Allows the waiter to request a redo after delivery when the customer reports an issue.
   * Only orders in READY or REDONE can be sent back for a redo.
   *
   * @param orderId Long ID of the order to request redo for
   * @param authentication The authentication object.
   * @return the updated Order object, or a 404 if order not found
   */
  @PutMapping("/{orderId}/waiter/redo")
  public ResponseEntity<Order> requestRedoByWaiter(@PathVariable Long orderId, Authentication authentication) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    // Allow redo for any order that is not cancelled
    // Allow redo for any order (even if the status isn't READY/REDONE/SERVED).
    // This avoids client-side state mismatch causing 400 responses.
    for (OrderItem item : order.getOrderItems()) {
      if (item.getItemStatus() != OrderItemStatus.CANCELLED) {
        item.setItemStatus(OrderItemStatus.PENDING);
      }
    }

    order.requestRedo();
    order.setUpdatedAt(LocalDateTime.now());
    Order saved = orderRepository.save(order);
    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyKitchenUpdate(saved, "Redo requested by waiter.", currentUserId);
    notificationService.notifyOrderRedoRequested(saved, "Redo requested", currentUserId);
    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/kitchen/confirm
   * Allows a kitchen staff to confirm an order after a waiter has accepted it and set the status to PENDING.
   * Only orders in PENDING state can be confirmed by kitchen.
   * 
   * @param orderId Long id of the order status being updated
   * @param authentication The authentication object.
   * @return the updated Order object, or a 404 if order not found, or 400 if the order's status isn't PENDING
   */
  @PutMapping("/{orderId}/kitchen/confirm")
  public ResponseEntity<Order> confirmOrderByKitchen(@PathVariable Long orderId, Authentication authentication) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    if (order.getOrderStatus() != OrderStatus.PENDING) {
      return ResponseEntity.badRequest().build();
    }

    order.startPreparing();
    Order saved = orderRepository.save(order);
    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyKitchenUpdate(saved, "Kitchen confirmed order and started preparing.", currentUserId);
    notificationService.notifyOrderStatusChanged(saved, "Kitchen confirmed order", currentUserId);
    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/kitchen/ready
   * Allows a kitchen staff to mark an order as ready after it has been prepared.
   * This also triggers the notification for the waiter.
   *
   * @param orderId Long ID of the order to mark as ready
   * @param authentication The authentication object.
   * @return the updated Order object or a 400 error if invalid
   */
  @PutMapping("/{orderId}/kitchen/ready")
  public ResponseEntity<Order> markOrderReadyByKitchen(@PathVariable Long orderId, Authentication authentication) {
    try {
      Long currentUserId = getCurrentUserId(authentication);
      Order saved = kitchenOrderService.markOrderReady(orderId, currentUserId);
      return ResponseEntity.ok(saved);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * PUT /orders/{orderId}/kitchen/reject
   * Allows the kitchen to reject an order and update its status to CANCELLED.
   * 
   * @param orderId Long id of the order status being updated
   * @param authentication The authentication object.
   * @return the updated Order object or a 404 error if not found
   */
  @PutMapping("/{orderId}/kitchen/reject")
  public ResponseEntity<Order> rejectOrderByKitchen(@PathVariable Long orderId, Authentication authentication) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    order.cancelOrder();
    Order saved = orderRepository.save(order);
    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyKitchenUpdate(saved, "Kitchen rejected order.", currentUserId);
    notificationService.notifyOrderStatusChanged(saved, "Kitchen rejected order", currentUserId);
    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/served
   * Marks an order as served. 
   * The sales count of the user who handled the order is increased by one.
   *
   * @param orderId Long id of the order to mark as served
   * @param authentication The authentication object.
   * @return updated order object or a 404 error if it was not found
   */
  @PutMapping("/{orderId}/served")
  public ResponseEntity<Order> markOrderAsServed(@PathVariable Long orderId, Authentication authentication) {

    Order order = orderRepository.findById(orderId).orElse(null);

    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    order.served();

    User attributedStaff = order.getAssignedWaiter() != null ? order.getAssignedWaiter() : order.getUser();
    if (attributedStaff != null) {
      attributedStaff.setSalesCount(attributedStaff.getSalesCount() + 1);
      attributedStaff.setTotalRevenue(attributedStaff.getTotalRevenue() + order.getTotalPrice());

      double orderProfit = 0.0;
      for (OrderItem item : order.getOrderItems()) {
        double price = item.getPriceAtOrderTime() != null ? item.getPriceAtOrderTime() : 0.0;
        double cost = item.getCostPriceAtOrderTime() != null ? item.getCostPriceAtOrderTime() : 0.0;
        
        // Defensive: if the snapshot cost looks like a bulk price error, heal it using current menu prices
        MenuItem mi = item.getMenuItem();
        if (mi != null && (cost <= 0 || (mi.getQuantityPerBulk() > 1 && cost >= mi.getCostPrice() * 0.8))) {
            cost = mi.getUnitCostPrice();
        }
        
        int qty = item.getQuantity() != null ? item.getQuantity() : 0;
        double itemProfit = (price - cost) * qty;
        orderProfit += itemProfit;

        if (mi != null) {
          mi.setTotalQuantitySold(mi.getTotalQuantitySold() + qty);
          mi.setTotalProfitRealized(mi.getTotalProfitRealized() + itemProfit);
          menuItemRepository.save(mi);
        }
      }
      attributedStaff.setTotalProfit(attributedStaff.getTotalProfit() + orderProfit);

      userRepository.save(attributedStaff);
    }

    Order saved = orderRepository.save(order);
    Long currentUserId = getCurrentUserId(authentication);
    notificationService.notifyOrderDelivered(saved, "Order served", currentUserId);

    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/restore
   * Allows a waiter to restore a cancelled order so that it can be processed again.
   * 
   * @param orderId Long id of the order to be restored
   * @param authentication The authentication object.
   * @return updated order object or 400 bad request if the order is not CANCELLED
   */
  @PutMapping("/{orderId}/restore")
  public ResponseEntity<Order> restoreCancelledOrder(@PathVariable Long orderId, Authentication authentication) {

    Order order = orderRepository.findById(orderId).orElse(null);

    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    // Restore order if it is cancelled, or if all included items are cancelled.
    boolean allItemsCancelled = order.getOrderItems().stream()
        .allMatch(item -> item.getItemStatus() == OrderItemStatus.CANCELLED);
    if (order.getOrderStatus() != OrderStatus.CANCELLED && !allItemsCancelled) {
      return ResponseEntity.badRequest().build();
    }

    // Restore order status and item statuses.
    order.setOrderStatus(OrderStatus.PENDING);
    order.setUpdatedAt(LocalDateTime.now());

    // Restore any cancelled items inside the order
    for (OrderItem item : order.getOrderItems()) {
      if (item.getItemStatus() == OrderItemStatus.CANCELLED) {
        item.setItemStatus(OrderItemStatus.PENDING);
      }
    }

    Order saved = orderRepository.save(order);
    notificationService.notifyOrderStatusChanged(saved, "Cancelled order restored", getCurrentUserId(authentication));
    return ResponseEntity.ok(saved);
  }

  /**
   * PUT /orders/{orderId}/items
   * Allows a waiter to add new items to an existing order.
   *
   * @param orderId Long id of the order
   * @param requestBody request containing items to add
   * @return updated order object or 404 if no items are given
   */
  @PutMapping("/{orderId}/items")
  @SuppressWarnings("unchecked")
  public ResponseEntity<Order> addItemsToExistingOrder(@PathVariable Long orderId,
      @RequestBody Map<String, Object> requestBody, Authentication authentication) {

    try {
      List<Map<String, Object>> items = (List<Map<String, Object>>) requestBody.get("items");

      if (items == null || items.isEmpty()) {
        return ResponseEntity.badRequest().build();
      }

      Order updatedOrder = orderService.addItemsToExistingOrder(orderId, items);

      return ResponseEntity.ok(updatedOrder);

    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }
}