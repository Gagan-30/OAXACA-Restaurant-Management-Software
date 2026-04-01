package uk.ac.rhul.cs2810.team28.model.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents a system user.
 */
@Entity
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  @Column(nullable = false, unique = true)
  private String username;

  @Column(nullable = false)
  private String password;

  private String role;

  @Column(name = "sales_count")
  private Integer salesCount = 0;

  @Column(name = "total_revenue")
  private Double totalRevenue = 0.0;

  @Column(name = "total_profit")
  private Double totalProfit = 0.0;

  @ElementCollection
  @CollectionTable(name = "password_history", joinColumns = @JoinColumn(name = "user_id"))
  @Column(name = "past_password_hash")
  private List<String> passwordHistory = new ArrayList<>();

  /**
   * Default constructor.
   */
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

  /**
   * Gets the user's name.
   * 
   * @return user's name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the user's name.
   * 
   * @param name user's name
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Gets the user's role.
   * 
   * @return user's role
   */
  public String getRole() {
    return role;
  }

  /**
   * Sets the user's role.
   * 
   * @param role user's role
   */
  public void setRole(String role) {
    this.role = role;
  }

  /**
   * Gets the user's ID.
   * 
   * @return user's ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Gets the user's username.
   * 
   * @return user's username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets the user's username.
   * 
   * @param username user's username
   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * Gets the user's password.
   * 
   * @return user's password
   */
  public String getPassword() {
    return password;
  }

  /**
   * Sets the user's password.
   * 
   * @param password user's password
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * Gets the user's sales count.
   * 
   * @return user's sales count
   */
  public int getSalesCount() {
    return salesCount != null ? salesCount : 0;
  }

  /**
   * Sets the user's sales count.
   * 
   * @param salesCount user's sales count
   */
  public void setSalesCount(int salesCount) {
    this.salesCount = salesCount;
  }

  /**
   * Gets the user's total revenue.
   * 
   * @return user's total revenue
   */
  public Double getTotalRevenue() {
    return totalRevenue != null ? totalRevenue : 0.0;
  }

  /**
   * Sets the user's total revenue.
   * 
   * @param totalRevenue user's total revenue
   */
  public void setTotalRevenue(Double totalRevenue) {
    this.totalRevenue = totalRevenue;
  }

  /**
   * Gets the user's total profit.
   * 
   * @return user's total profit
   */
  public Double getTotalProfit() {
    return totalProfit != null ? totalProfit : 0.0;
  }

  /**
   * Sets the user's total profit.
   * 
   * @param totalProfit user's total profit
   */
  public void setTotalProfit(Double totalProfit) {
    this.totalProfit = totalProfit;
  }

  public List<String> getPasswordHistory() {
    return passwordHistory;
  }

  public void setPasswordHistory(List<String> passwordHistory) {
    this.passwordHistory = passwordHistory;
  }

}