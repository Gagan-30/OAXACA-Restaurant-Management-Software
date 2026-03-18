package uk.ac.rhul.cs2810.team28.repository.order;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;


/**
 * Repository for the Order Entity.
 */
public interface OrderRepository extends CrudRepository<Order, Long> {

  // this is filter the orders with enum values stored in order status.
  List<Order> findByOrderStatus(OrderStatus orderStatus);

  List<Order> findByTableNumber(Integer tableNumber);

}
