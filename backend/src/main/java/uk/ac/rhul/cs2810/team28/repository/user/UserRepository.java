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
   * @param username String username being searched for
   * @return the found user
   */
  Optional<User> findByUsername(String username);

  /**
   * Finds users by role.
   * 
   * @param role String role being searched for
   * @return the list of users with given role
   */
  List<User> findByRole(String role);

}