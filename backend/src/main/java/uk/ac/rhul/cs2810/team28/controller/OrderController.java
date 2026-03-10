package uk.ac.rhul.cs2810.team28.controller;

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
import uk.ac.rhul.cs2810.team28.model.*;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;
import uk.ac.rhul.cs2810.team28.service.KitchenOrderService;
import uk.ac.rhul.cs2810.team28.service.OrderService;

/**
 * Rest controller for an Order and OrderItems.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderRepository orderRepository;
  private final MenuItemRepository menuItemRepository;
  private final WaiterRepository waiterRepository;
  private final OrderService orderService;
  private final KitchenOrderService kitchenOrderService;

  public OrderController(
      OrderRepository orderRepository,
      MenuItemRepository menuItemRepository,
      WaiterRepository waiterRepository,
      OrderService orderService,
      KitchenOrderService kitchenOrderService) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
    this.waiterRepository = waiterRepository;
    this.orderService = orderService;
    this.kitchenOrderService = kitchenOrderService;
  }

  /**
   * GET /orders
   * <p>
   * Returns a list of all orders in the system.
   *
   * @return : list of Order objects
   */
  @GetMapping
  public List<Order> getOrders(
      @RequestParam(name = "status", required = false) OrderStatus status) {

    // If status is not provided, keep current behaviour basically it will return all in the list.
    if (status == null) {
      return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
          .collect(Collectors.toList());
    }

    // If status is provided, return filtered list
    return orderRepository.findByOrderStatus(status);
  }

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
   * <p>
   * Returns a single order by its ID.
   *
   * @param orderId : the ID of the order to retrieve
   * @return : ResponseEntity containing the Order if found, or 404 Not Found
   */
  @GetMapping("/{orderId}")
  public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
    return orderRepository.findById(orderId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
  }

  /**
   * POST /orders
   * Creates order for a table
   *
   * @param orderData : JSON data containing "tableNumber" of order, list of menu "items"
   * containing the "menuItemId", the "quantity" and any "specialInstructions" if given.
   * @return : the created Order
   */
  @PostMapping
  @Transactional
  public ResponseEntity<Order> createOrder(
      @RequestBody Map<String, Object> orderData,
      Authentication authentication) {

    Integer tableNumber = (Integer) orderData.get("tableNumber");
    List<Map<String, Object>> menuItems = (List<Map<String, Object>>) orderData.get("items");

    if (tableNumber == null || tableNumber <= 0 || menuItems == null || menuItems.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }

    Order order = new Order();
    order.setTableNumber(tableNumber);
    order.setOrderStatus(OrderStatus.ACCEPT_PENDING);
    order.setCreatedAt(LocalDateTime.now());
    order.setUpdatedAt(LocalDateTime.now());

    Waiter assignedWaiter = null;
    if (authentication != null
        && authentication.isAuthenticated()
        && authentication.getName() != null
        && !"anonymousUser".equals(authentication.getName())) {
      assignedWaiter = waiterRepository.findByUsername(authentication.getName()).orElse(null);
    }

    if (assignedWaiter == null) {
      assignedWaiter = waiterRepository.findByUsername("waiter").orElse(null);
    }

    if (assignedWaiter == null) {
      assignedWaiter = StreamSupport.stream(waiterRepository.findAll().spliterator(), false)
          .findFirst()
          .orElse(null);
    }

    if (assignedWaiter == null) {
      Waiter systemWaiter = new Waiter();
      systemWaiter.setName("System Waiter");
      systemWaiter.setUsername("system_waiter");
      systemWaiter.setPassword("password");
      systemWaiter.setRole("WAITER");
      assignedWaiter = waiterRepository.save(systemWaiter);
    }

    order.setWaiter(assignedWaiter);

    for (Map<String, Object> item : menuItems) {
      Long menuItemId = Long.valueOf(item.get("menuItemId").toString());
      int quantity = Integer.parseInt(item.get("quantity").toString());

      MenuItem menuItem = menuItemRepository.findById(menuItemId).orElse(null);
      if (menuItem == null || quantity <= 0) {
        return ResponseEntity.badRequest().build();
      }

      OrderItem orderItem = new OrderItem();
      orderItem.setOrder(order);
      orderItem.setMenuItem(menuItem);
      orderItem.setQuantity(quantity);
      orderItem.setPriceAtOrderTime(menuItem.getPrice());
      orderItem.setSpecialInstructions((String) item.getOrDefault("specialInstructions", null));
      orderItem.setItemStatus(OrderItemStatus.PENDING);

      order.addOrderItem(orderItem);
    }

    Order savedOrder = orderService.calculateTotalOrderPrice(order);
    savedOrder = orderRepository.save(savedOrder);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
  }

  /**
   * PUT /orders/{orderId}
   * <p>
   * Updates the details of an existing order.
   *
   * @param orderId : the ID of the order to update
   * @param updatedOrder : the order object containing updated fields
   * @return : ResponseEntity containing the updated order, or 404 if not found
   */
  @PutMapping("/{orderId}")
  public ResponseEntity<Order> updateOrder(@PathVariable Long orderId, @RequestBody Order updatedOrder) {
    return orderRepository.findById(orderId)
            .map(existing -> {
              existing.setTableNumber(updatedOrder.getTableNumber());
              existing.setOrderStatus(updatedOrder.getOrderStatus());
              existing.setUpdatedAt(LocalDateTime.now());
              Order saved = orderRepository.save(existing);
              return ResponseEntity.ok(saved);
            }).orElse(ResponseEntity.notFound().build());
  }

  /**
   * DELETE /orders/{orderId}
   * <p>
   * Deletes an order by its ID.
   *
   * @param orderId : the ID of the order to delete
   * @return : ResponseEntity with status 204 No Content if deleted, or 404 if not found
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
   * <p>
   * Returns all orders of a specific status at once
   *
   * @param status: string Enum of the status to get
   */
  @GetMapping("/items")
  public List<OrderItem> getAllOrderItemsByStatus(@RequestParam OrderItemStatus status) {
    return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
            .flatMap(order -> order.getOrderItems().stream())
            .filter(item -> item.getItemStatus() == status)
            .collect(Collectors.toList());
  }

  /**
   * PUT /orders/{id}/status Updates order status
   *
   * @param orderId : Long id of the order status being updated
   * @param itemId: Long id of the item status being updated
   * @param status : string Enum of the status to update to
   */
  @PutMapping("/{orderId}/items/{itemId}/status")
  public ResponseEntity<Void> updateOrderItemStatus(
          @PathVariable Long orderId,
          @PathVariable Long itemId,
          @RequestParam OrderItemStatus status) {

    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null)  return ResponseEntity.notFound().build();

    OrderItem orderItem = order.getOrderItems().stream()
                    .filter(item -> item.getId().equals(itemId))
                    .findFirst().orElse(null);

    if (orderItem == null) return ResponseEntity.notFound().build();

    orderItem.setItemStatus(status);
    order.setUpdatedAt(LocalDateTime.now());

    orderRepository.save(order); // Saves both order and items
    return ResponseEntity.ok().build();
  }

  @PutMapping("/{orderId}/waiter/accept")
  public ResponseEntity<Order> acceptOrderByWaiter(@PathVariable Long orderId) {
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
    return ResponseEntity.ok(orderRepository.save(order));
  }

  @PutMapping("/{orderId}/kitchen/confirm")
  public ResponseEntity<Order> confirmOrderByKitchen(@PathVariable Long orderId) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    if (order.getOrderStatus() != OrderStatus.PENDING) {
      return ResponseEntity.badRequest().build();
    }

    order.startPreparing();
    return ResponseEntity.ok(orderRepository.save(order));
  }
  
  /**
   * PUT /orders/{orderId}/kitchen/ready
   * Marks an order as READY when kitchen has finished preparing it.
   *
   * @param orderId the id of the order to mark as ready
   * @return the updated order, or 404 if not found, or 400 if state is invalid
   */
  @PutMapping("/{orderId}/kitchen/ready")
  public ResponseEntity<Order> markOrderReadyByKitchen(@PathVariable Long orderId) {
    try {
      Order updatedOrder = kitchenOrderService.markOrderReady(orderId);
      return ResponseEntity.ok(updatedOrder);
    } catch (IllegalArgumentException e) {
      if (e.getMessage().contains("not found")) {
        return ResponseEntity.notFound().build();
      }
      return ResponseEntity.badRequest().build();
    }
  }

  @PutMapping("/{orderId}/kitchen/reject")
  public ResponseEntity<Order> rejectOrderByKitchen(@PathVariable Long orderId) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    order.cancelOrder();
    return ResponseEntity.ok(orderRepository.save(order));
  }
}