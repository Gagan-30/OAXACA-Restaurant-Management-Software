package uk.ac.rhul.cs2810.team28.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.transaction.Transactional;
import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.model.*;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;

/**
 * Rest controller for an Order.
 */
@RestController
@RequestMapping("/orders")
/*
 * Class for working with orders on the database. Contains methods to accept/create orders, fetch
 * order details, and to update status of the order
 */

public class OrderController {

  private OrderRepository orderRepository;
  private MenuItemRepository menuItemRepository;

  public OrderController(OrderRepository orderRepository, MenuItemRepository menuItemRepository) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
  }

  /**
   * POST /orders
   * Creates order for a table
   * @param orderData : JSON data containing "tableNumber" of order, list of menu "items" 
   * containing the "menuItemId", the "quantity" and any "specialInstructions" if given.
   * @return the created Order
   */

  @PostMapping
  @Transactional
  public ResponseEntity<Order> createOrder(@RequestBody Map<String, Object> orderData) {
    
    Integer tableNumber = (Integer) orderData.get("tableNumber");
    List<Map<String, Object>> menuItems = (List<Map<String, Object>>) orderData.get("items");
    
    if (tableNumber == null || tableNumber <= 0 || menuItems == null || menuItems.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }
    
    Order order = new Order();
    order.setTableNumber(tableNumber);
    order.setOrderStatus(OrderStatus.PENDING);
    order.setCreatedAt(LocalDateTime.now());
    order.setUpdatedAt(LocalDateTime.now());

    for (Map<String, Object> item : menuItems) {
      Long menuItemId = Long.valueOf(item.get("menuItemId").toString());
      Integer quantity = Integer.valueOf(item.get("quantity").toString());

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

    Order savedOrder = orderRepository.save(order);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
  }
  
  /**
   * GET /orders/{id}
   * <p>
   * Returns a specific order by taking ID parameter
   */
  @GetMapping("/{id}")
  public ResponseEntity<Order> getOrder(@PathVariable Long id) {
    Order order = orderRepository.findById(id).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(order);
  }

  /**
   * GET /orders
   * <p>
   * Returns all orders at once
   */
  @GetMapping
  public List<Order> getAllOrders() {
    return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
        .collect(Collectors.toList());
  }

  /**
   * PUT /orders/{id}/status Updates order status
   *
   * @param id : Long id of the order being updated
   * @param status : string to update the status to
   */
  @PutMapping("/{id}/status")
  public ResponseEntity<Void> updateOrderStatus(@PathVariable Long id,
                                                @RequestParam OrderStatus status) {
    Order order = orderRepository.findById(id).orElse(null);
    if (order == null)  return ResponseEntity.notFound().build();


    order.setOrderStatus(status);
    order.setUpdatedAt(LocalDateTime.now());
    orderRepository.save(order);

    return ResponseEntity.ok().build();
  }
}