package uk.ac.rhul.cs2810.team28.repository.user;

import java.util.Optional;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.user.User;

/**
 * A repository extending CrudRepository that maps User objects.
 */
public interface UserRepository extends CrudRepository<User, Long> {

  /**
   * Finds a user by username.
   * 
   * @param username the username
   * @return the user
   */
  Optional<User> findByUsername(String username);

  /**
   * Finds users by role.
   * 
   * @param role the role
   * @return the list of users
   */
  List<User> findByRole(String role);

}