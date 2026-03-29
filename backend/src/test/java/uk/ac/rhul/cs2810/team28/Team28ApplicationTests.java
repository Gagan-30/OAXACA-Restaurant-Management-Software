package uk.ac.rhul.cs2810.team28;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

/**
 * Tests for Team28Application bean methods.
 */
class Team28ApplicationTest {

  /**
   * Tests that seedAdminUser creates an admin user when none exists.
   */
  @Test // Test 1
  void seedAdminUserTest() throws Exception {

    assertDoesNotThrow(() -> Team28Application.main(new String[] {}));

    Team28Application app = new Team28Application();
    UserRepository userRepository = mock(UserRepository.class);
    PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);

    when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

    CommandLineRunner runner = app.seedAdminUser(userRepository, passwordEncoder, jdbcTemplate);
    runner.run();

    verify(jdbcTemplate).execute("DROP TABLE IF EXISTS waiter CASCADE");
    verify(userRepository).findByUsername("admin");
    verify(passwordEncoder).encode("password");

    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());

    User savedUser = userCaptor.getValue();
    assertNotNull(savedUser);
    assertEquals("First_admin", savedUser.getName());
    assertEquals("admin", savedUser.getUsername());
    assertEquals("encodedPassword", savedUser.getPassword());
    assertEquals("ADMIN", savedUser.getRole());
  }

  /**
   * Tests that seedAdminUser does not create a new admin if one already exists.
   */
  @Test // Test 2
  void NotCreateAdminWhenAlreadyExistsTest() throws Exception {
    Team28Application app = new Team28Application();
    UserRepository userRepository = mock(UserRepository.class);
    PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);

    when(userRepository.findByUsername("admin")).thenReturn(Optional.of(new User()));

    CommandLineRunner runner = app.seedAdminUser(userRepository, passwordEncoder, jdbcTemplate);
    runner.run();

    verify(jdbcTemplate).execute("DROP TABLE IF EXISTS waiter CASCADE");
    verify(userRepository).findByUsername("admin");
    verify(userRepository, never()).save(any(User.class));
    verify(passwordEncoder, never()).encode(anyString());
  }

  /**
   * Tests that seedDefaultTables creates the 12 default restaurant tables when none exist.
   */
  @Test // Test 3
  void createsDefaultTablesWhenRepositoryIsEmptyTest() throws Exception {
    Team28Application app = new Team28Application();
    TableRepository tableRepository = mock(TableRepository.class);

    when(tableRepository.count()).thenReturn(0L);

    CommandLineRunner runner = app.seedDefaultTables(tableRepository);
    runner.run();

    verify(tableRepository).count();
    verify(tableRepository, times(12)).save(any(RestaurantTable.class));
  }

  /**
   * Tests that seedDefaultTables does nothing when tables already exist.
   */
  @Test // Test 4
  void doesNothingWhenTablesAlreadyExistTest() throws Exception {
    Team28Application app = new Team28Application();
    TableRepository tableRepository = mock(TableRepository.class);

    when(tableRepository.count()).thenReturn(3L);

    CommandLineRunner runner = app.seedDefaultTables(tableRepository);
    runner.run();

    verify(tableRepository).count();
    verify(tableRepository, never()).save(any(RestaurantTable.class));
  }

}