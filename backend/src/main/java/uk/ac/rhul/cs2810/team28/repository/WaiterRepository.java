package uk.ac.rhul.cs2810.team28.repository;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.Waiter;

/**
 * A repository extending CrudRepository that maps Waiter objects.
 */
public interface WaiterRepository extends CrudRepository<Waiter, Long> {

  Optional<Waiter> findByUsername(String username);

}
