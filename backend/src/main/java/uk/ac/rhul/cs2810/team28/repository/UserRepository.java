package uk.ac.rhul.cs2810.team28.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.User;

/**
 * A repository extending CrudRepository that maps User objects.
 */
public interface UserRepository extends CrudRepository<User, Long> {

  Optional<User> findByUsername(String username);

  List<User> findByRole(String role);

}