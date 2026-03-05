package uk.ac.rhul.cs2810.team28.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.Waiter;
import java.util.List;
import java.util.Optional;

public interface TableRepository extends CrudRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByAssignedWaiter(Waiter waiter);
    List<RestaurantTable> findByAssignedWaiterIsNull();
    List<RestaurantTable> findBySection(String section);
    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);
    List<RestaurantTable> findByOccupied(boolean occupied);
}