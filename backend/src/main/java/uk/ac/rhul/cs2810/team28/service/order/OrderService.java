package uk.ac.rhul.cs2810.team28.service.order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import uk.ac.rhul.cs2810.team28.service.order.OrderValidationService;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final NotificationService notificationService;
  private final OrderValidationService orderValidationService;

  public OrderService(OrderRepository orderRepository, NotificationService notificationService,
      OrderValidationService orderValidationService) {
    this.orderRepository = orderRepository;
    this.notificationService = notificationService;
    this.orderValidationService = orderValidationService;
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

  /**
   * Adds new items to an existing order.
   *
   * @param orderId the id of the existing order
   * @param items the items to add
   * @return the updated order
   */
  @Transactional
  public Order addItemsToExistingOrder(Long orderId, List<Map<String, Object>> items) {

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found"));

    // Only allow adding items in early stages
    if (order.getOrderStatus() != OrderStatus.ACCEPT_PENDING
        && order.getOrderStatus() != OrderStatus.PENDING) {
      throw new IllegalArgumentException("Order cannot be modified at this stage");
    }

    for (Map<String, Object> itemData : items) {

      Long menuItemId = Long.valueOf(itemData.get("menuItemId").toString());
      int quantity = Integer.parseInt(itemData.get("quantity").toString());
      String specialInstructions = (String) itemData.getOrDefault("specialInstructions", null);

      MenuItem menuItem = orderValidationService.validateOrderItem(menuItemId, quantity);

      OrderItem orderItem = new OrderItem();
      orderItem.setMenuItem(menuItem);
      orderItem.setQuantity(quantity);
      orderItem.setPriceAtOrderTime(menuItem.getPrice());
      orderItem.setSpecialInstructions(specialInstructions);
      orderItem.setItemStatus(OrderItemStatus.PENDING);

      order.addOrderItem(orderItem);
    }

    // reuse your existing method
    order.setUpdatedAt(LocalDateTime.now());
    return calculateTotalOrderPrice(order);
  }
}
