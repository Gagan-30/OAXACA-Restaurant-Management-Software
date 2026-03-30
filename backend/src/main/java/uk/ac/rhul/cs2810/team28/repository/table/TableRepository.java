package uk.ac.rhul.cs2810.team28.repository.table;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import java.util.List;
import java.util.Optional;

/**
 * Repository for the RestaurantTable Entity.
 */
public interface TableRepository extends CrudRepository<RestaurantTable, Long> {

    /**
     * Finds tables assigned to a specific waiter.
     * 
     * @param waiter the waiter
     * @return the list of tables
     */
    List<RestaurantTable> findByAssignedWaiter(User waiter);

    /**
     * Finds tables that are not assigned to any waiter.
     * 
     * @return the list of tables
     */
    List<RestaurantTable> findByAssignedWaiterIsNull();

    /**
     * Finds tables in a specific section.
     * 
     * @param section the section
     * @return the list of tables
     */
    List<RestaurantTable> findBySection(String section);

    /**
     * Finds a table by table number.
     * 
     * @param tableNumber the table number
     * @return the table
     */
    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);

    /**
     * Finds tables that are occupied.
     * 
     * @param occupied the occupied status
     * @return the list of tables
     */
    List<RestaurantTable> findByOccupied(boolean occupied);
}