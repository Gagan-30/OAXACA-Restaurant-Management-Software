package uk.ac.rhul.cs2810.team28.service.order;

import java.time.LocalDateTime;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

/**
 * Service class handles kitchen actions such as confirming and rejecting
 * orders.
 */
@Service
public class KitchenOrderService {

  private static final Logger logger = LoggerFactory.getLogger(KitchenOrderService.class);

  private final OrderRepository orderRepository;
  private final NotificationService notificationService;

  /**
   * Constructor for KitchenOrderService.
   * 
   * @param orderRepository     the order repository
   * @param notificationService the notification service
   */
  public KitchenOrderService(OrderRepository orderRepository,
      NotificationService notificationService) {
    this.orderRepository = orderRepository;
    this.notificationService = notificationService;
  }

  /**
   * Checks that the order exists and is currently in PENDING state.
   *
   * @param orderId Long id of the order being checked
   * @return the Order if it exists and is in PENDING state, or error if not found
   */
  public Order validateOrderIsPending(Long orderId) {

    if (orderId == null) {
      throw new IllegalArgumentException("Order id cannot be null");
    }

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    if (order.getOrderStatus() != OrderStatus.PENDING) {
      throw new IllegalArgumentException(
          "Order must be in PENDING state. Current state: " + order.getOrderStatus());
    }

    return order;
  }

  /**
   * Confirms the order by updating its status and updated_at timestamp.
   *
   * @param orderId Long id of the order to confirm
   * @return the updated Order after saving
   */
  public Order confirmOrder(Long orderId) {

    Order order = validateOrderIsPending(orderId);

    order.setOrderStatus(OrderStatus.IN_PROGRESS);
    order.setUpdatedAt(LocalDateTime.now());

    return orderRepository.save(order);
  }

  /**
   * Marks the order as READY when kitchen has finished preparing it.
   *
   * @param orderId Long id of the order to mark as ready
   * @return the updated Order after saving or error if the order was not found or is in incompatible state
   */
  public Order markOrderReady(Long orderId, Long createdByUserId) {

    if (orderId == null) {
      throw new IllegalArgumentException("Order id cannot be null");
    }

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    if (order.getOrderStatus() != OrderStatus.IN_PROGRESS
        && order.getOrderStatus() != OrderStatus.PENDING
        && order.getOrderStatus() != OrderStatus.REDO_REQUESTED) {
      throw new IllegalArgumentException(
          "Order must be in PENDING, IN_PROGRESS, or REDO_REQUESTED state. Current state: "
              + order.getOrderStatus());
    }

    if (order.getOrderStatus() == OrderStatus.PENDING) {
      order.startPreparing();
    }

    if (order.getOrderStatus() == OrderStatus.REDO_REQUESTED) {
      order.redoReadyToServe();
    } else {
      order.readyToServe();
    }

    try {
      notificationService.notifyWaiterOrderReady(order, createdByUserId);
    } catch (Exception ex) {
      logger.error("Failed to send ready notification for order {}", orderId, ex);
    }

    return orderRepository.save(order);
  }

  /**
   * Rejects the order by updating its status and updated_at timestamp.
   *
   * @param orderId Long id of the order to reject
   * @return the updated Order after saving
   */
  public Order rejectOrder(Long orderId) {

    Order order = validateOrderIsPending(orderId);

    order.setOrderStatus(OrderStatus.CANCELLED);
    order.setUpdatedAt(LocalDateTime.now());

    return orderRepository.save(order);
  }

  /**
   * Calculates time elapsed since order creation.
   *
   * @param orderId Long id of the order
   * @return the time elapsed since order creation.
   */
  public String getTimeSinceOrder(Long orderId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    LocalDateTime now = LocalDateTime.now();
    LocalDateTime createdAt = order.getCreatedAt();

    // Handle case where createdAt might be null, i.e. order was never created
    if (createdAt == null) {
      return "Creation time not available";
    }

    Duration duration = Duration.between(createdAt, now);

    long hours = duration.toHours();
    long minutes = duration.toMinutesPart();

    if (hours > 0) {
      return String.format("%d hour%s %d minute%s",
          hours, hours == 1 ? "" : "s",
          minutes, minutes == 1 ? "" : "s");
    } else {
      return String.format("%d minute%s",
          minutes, minutes == 1 ? "" : "s");
    }
  }
}