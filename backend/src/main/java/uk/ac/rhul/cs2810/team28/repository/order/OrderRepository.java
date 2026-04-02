package uk.ac.rhul.cs2810.team28.repository.order;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;

/**
 * Repository for the Order Entity.
 */
public interface OrderRepository extends CrudRepository<Order, Long> {

  /**
   * Finds orders by order status.
   * 
   * @param orderStatus the order status
   * @return the list of orders
   */
  List<Order> findByOrderStatus(OrderStatus orderStatus);

  /**
   * Finds orders by table number.
   * 
   * @param tableNumber Int table number
   * @return the list of orders
   */
  List<Order> findByTableNumber(Integer tableNumber);

}
