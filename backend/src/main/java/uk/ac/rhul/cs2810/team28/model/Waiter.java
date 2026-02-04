package uk.ac.rhul.cs2810.team28.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Represents a waiter working in the  system. 
 */
@Entity
public class Waiter {
	
	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String name;
	private String role;
	
	// Default constructor required by JPA
	public Waiter() {
	}
	
	/**
	 * Creates a waiter with name and role.
	 *
	 * @param name the waiter's name
	 * @param role the waiter's role
	 */
	public Waiter(String name, String role) {
		this.setName(name);
		this.setRole(role);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Long getId() {
		return id;
	}
}
