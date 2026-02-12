package uk.ac.rhul.cs2810.team28.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.Order;


/**
 * Repository for the Order Entity.
 */
public interface OrderRepository extends CrudRepository<Order, Long> {

}
