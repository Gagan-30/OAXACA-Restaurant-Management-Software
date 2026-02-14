package uk.ac.rhul.cs2810.team28.service;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.Order;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;

@Service
public class KitchenOrderService {

  private final OrderRepository orderRepository;

  public KitchenOrderService(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  // Bullet point 4: Validate order is in PLACED state
  public Order validateOrderIsPlaced(Long orderId) {

    if (orderId == null) {
      throw new IllegalArgumentException("Order id cannot be null");
    }

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    if (!"PLACED".equals(order.getOrderStatus())) {
      throw new IllegalArgumentException(
          "Order must be in PLACED state. Current state: " + order.getOrderStatus());
    }

    return order;
  }
}