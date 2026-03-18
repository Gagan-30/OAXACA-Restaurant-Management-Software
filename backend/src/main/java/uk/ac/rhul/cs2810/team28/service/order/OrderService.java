package uk.ac.rhul.cs2810.team28.service.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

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

    Long creatorId = null;
    if (savedOrder.getUser() != null) {
      creatorId = savedOrder.getUser().getId();
    }

    notificationService.notifyOrderCreated(savedOrder, creatorId);
    notificationService.notifyNewCustomerOrder(savedOrder, creatorId);
    return savedOrder;

  }
}
