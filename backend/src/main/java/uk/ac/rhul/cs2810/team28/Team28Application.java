package uk.ac.rhul.cs2810.team28;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;

/**
 * Main application class for the restaurant management system.
 */
@SpringBootApplication
@EnableScheduling
public class Team28Application {

	/**
	 * Main method to run the application.
	 * 
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(Team28Application.class, args);
	}

	/**
	 * Seeds the database with an admin user if it doesn't exist.
	 * 
	 * @param userRepository  the user repository
	 * @param passwordEncoder the password encoder
	 * @param jdbcTemplate    the JDBC template
	 * @return a command line runner that seeds the database
	 */
	@Bean
	CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder,
			JdbcTemplate jdbcTemplate) {
		return args -> {
			jdbcTemplate.execute("DROP TABLE IF EXISTS waiter CASCADE");
			if (userRepository.findByUsername("admin").isEmpty()) {
				User admin = new User();
				admin.setName("First_admin");
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("password"));
				admin.setRole("ADMIN");
				userRepository.save(admin);
			}
		};
	}

	/**
	 * Seeds the database with default tables if it doesn't exist.
	 * 
	 * @param tableRepository the table repository
	 * @return a command line runner that seeds the database
	 */
	@Bean
	CommandLineRunner seedDefaultTables(TableRepository tableRepository) {
		return args -> {
			if (tableRepository.count() > 0) {
				return;
			}

			tableRepository.save(new RestaurantTable(1, 2, "A"));
			tableRepository.save(new RestaurantTable(2, 2, "A"));
			tableRepository.save(new RestaurantTable(3, 4, "A"));
			tableRepository.save(new RestaurantTable(4, 4, "A"));
			tableRepository.save(new RestaurantTable(5, 4, "B"));
			tableRepository.save(new RestaurantTable(6, 4, "B"));
			tableRepository.save(new RestaurantTable(7, 6, "B"));
			tableRepository.save(new RestaurantTable(8, 6, "B"));
			tableRepository.save(new RestaurantTable(9, 6, "C"));
			tableRepository.save(new RestaurantTable(10, 8, "C"));
			tableRepository.save(new RestaurantTable(11, 8, "C"));
			tableRepository.save(new RestaurantTable(12, 8, "C"));
		};
	}

}
