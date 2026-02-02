package uk.ac.rhul.cs2810.team28.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.MenuItem;

/**
 * A repository extending CrudRepository that maps MenuItem objects.
 */
public interface MenuItemRepository extends CrudRepository<MenuItem, Long> {

}
