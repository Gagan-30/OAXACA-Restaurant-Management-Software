package uk.ac.rhul.cs2810.team28;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.Waiter;
import uk.ac.rhul.cs2810.team28.repository.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.WaiterRepository;

@SpringBootApplication
public class Team28Application {

	public static void main(String[] args) {
		SpringApplication.run(Team28Application.class, args);
	}

	@Bean
	CommandLineRunner seedAdminUser(WaiterRepository waiterRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (waiterRepository.findByUsername("admin").isEmpty()) {
				Waiter admin = new Waiter();
				admin.setName("First_admin");
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("password"));
				admin.setRole("ADMIN");
				waiterRepository.save(admin);
			}
		};
	}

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
