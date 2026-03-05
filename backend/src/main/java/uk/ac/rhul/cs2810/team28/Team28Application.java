package uk.ac.rhul.cs2810.team28;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.Waiter;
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

}
