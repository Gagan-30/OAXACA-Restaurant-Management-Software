package uk.ac.rhul.cs2810.team28.model.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents a system user. 
 */
@Entity
@Table(name = "users")
public class User {
	
	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
    // NEW: login username
	private String name;
    @Column(nullable = false, unique = true)
    private String username;

    // NEW: login password
    @Column(nullable = false)
    private String password;

	private String role;
	
	@Column(name = "sales_count")
	private Integer salesCount = 0;

	@Column(name = "total_revenue")
	private Double totalRevenue = 0.0;

	@Column(name = "total_profit")
	private Double totalProfit = 0.0;

	
	// Default constructor required by JPA
	public User() {
	}
	
	/**
	 * Creates a user with name and role.
	 *
	 * @param name the user's name
	 * @param role the user's role
	 */
    public User(String name, String role) {
      this.name = name;
      this.role = role;
    }

    public User(String name, String role, String username, String password) {
      this.name = name;
      this.role = role;
      this.username = username;
      this.password = password;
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

    public String getUsername() {
      return username;
    }

    public void setUsername(String username) {
      this.username = username;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
    }
    
	public int getSalesCount() {
	  	  return salesCount != null ? salesCount : 0;
    }
    
    public void setSalesCount(int salesCount) {
    	  this.salesCount = salesCount;
    }

    public Double getTotalRevenue() {
        return totalRevenue != null ? totalRevenue : 0.0;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Double getTotalProfit() {
        return totalProfit != null ? totalProfit : 0.0;
    }

    public void setTotalProfit(Double totalProfit) {
        this.totalProfit = totalProfit;
    }


  }
