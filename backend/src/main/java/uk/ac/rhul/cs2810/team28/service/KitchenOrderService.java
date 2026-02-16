package uk.ac.rhul.cs2810.team28.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.Order;
import uk.ac.rhul.cs2810.team28.model.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.OrderRepository;

/**
 * Service class handles kitchen actions such as confirming and rejecting orders.
 */
@Service
public class KitchenOrderService {

  private final OrderRepository orderRepository;

  public KitchenOrderService(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  /**
   * Checks that the order exists and is currently in PLACED state.
   *
   * @param orderId is the id of the order being checked
   * @return the Order if it exists and is in PLACED state
   */
  public Order validateOrderIsAcceptPending(Long orderId) {

    if (orderId == null) {
      throw new IllegalArgumentException("Order id cannot be null");
    }

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    if (order.getOrderStatus() != OrderStatus.ACCEPT_PENDING) {
      throw new IllegalArgumentException(
          "Order must be in ACCEPT_PENDING state. Current state: " + order.getOrderStatus());
    }

    return order;
  }
  
  /**
   * Confirms the order by updating its status and updated_at timestamp.
   *
   * @param orderId the id of the order to confirm
   * @return the updated Order after saving
   */
  public Order confirmOrder(Long orderId) {
	  
	Order order = validateOrderIsAcceptPending(orderId);

    order.setOrderStatus(OrderStatus.PENDING);
	order.setUpdatedAt(LocalDateTime.now());

	return orderRepository.save(order);
  }

	/**
	 * Rejects the order by updating its status and updated_at timestamp.
	 *
	 * @param orderId the id of the order to reject
	 * @return the updated Order after saving
	 */
  public Order rejectOrder(Long orderId) {
	  
	  Order order = validateOrderIsAcceptPending(orderId); 
	  
	  order.setOrderStatus(OrderStatus.CANCELLED);
	  order.setUpdatedAt(LocalDateTime.now());

	  return orderRepository.save(order);
  }
  
}