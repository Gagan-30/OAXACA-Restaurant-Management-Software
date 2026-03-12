package uk.ac.rhul.cs2810.team28.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.Order;
import uk.ac.rhul.cs2810.team28.model.OrderItem;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final NotificationService notificationService;

  public OrderService(OrderRepository orderRepository, NotificationService notificationService) {
    this.orderRepository = orderRepository;
    this.notificationService = notificationService;
  }

  @Transactional
  public Order calculateTotalOrderPrice(Order order) {
    double total = 0.0;

    for (OrderItem item : order.getOrderItems()) {
      double menuPrice = item.getMenuItem().getPrice();
      item.setPriceAtOrderTime(menuPrice);
      total += menuPrice * item.getQuantity();
      item.setOrder(order);
    }

    order.setTotalPrice(total);

    // Persist the order and its items
    Order savedOrder = orderRepository.save(order);
    notificationService.notifyOrderCreated(savedOrder);
    notificationService.notifyNewCustomerOrder(savedOrder);
    return savedOrder;

  }
}
