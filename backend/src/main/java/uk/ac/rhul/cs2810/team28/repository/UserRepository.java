package uk.ac.rhul.cs2810.team28.repository;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.User;

/**
 * A repository extending CrudRepository that maps User objects.
 */
public interface UserRepository extends CrudRepository<User, Long> {

  Optional<User> findByUsername(String username);

}