package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.user.User;

/**
 * Data Transfer Object for Staff Member
 */
public class StaffMemberDTO {
    private Long id;
    private String name;
    private String username;
    private String role;
    private int salesCount;
    private double totalRevenue;
    private double totalProfit;

    /**
     * Default constructor for creating empty StaffMemberDTO.
     */
    public StaffMemberDTO() {
    }

    /**
     * Constructor for creating a new staff member DTO from a User entity.
     *
     * @param user User entity
     */
    public StaffMemberDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.username = user.getUsername();
        this.role = user.getRole();
        this.salesCount = user.getSalesCount();
        this.totalRevenue = user.getTotalRevenue();
        this.totalProfit = user.getTotalProfit();
    }

    /**
     * Gets the staff member ID.
     *
     * @return staff member ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the staff member ID.
     *
     * @param id staff member ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the staff member name.
     *
     * @return staff member name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the staff member name.
     *
     * @param name staff member name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the staff member username.
     *
     * @return staff member username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the staff member username.
     *
     * @param username staff member username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the staff member role.
     *
     * @return staff member role
     */
    public String getRole() {
        return role;
    }

    /**
     * Sets the staff member role.
     *
     * @param role staff member role
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Gets the number of sales.
     *
     * @return number of sales
     */
    public int getSalesCount() {
        return salesCount;
    }

    /**
     * Sets the number of sales.
     *
     * @param salesCount number of sales
     */
    public void setSalesCount(int salesCount) {
        this.salesCount = salesCount;
    }

    /**
     * Gets the total revenue.
     *
     * @return total revenue
     */
    public double getTotalRevenue() {
        return totalRevenue;
    }

    /**
     * Sets the total revenue.
     *
     * @param totalRevenue total revenue
     */
    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    /**
     * Gets the total profit.
     *
     * @return total profit
     */
    public double getTotalProfit() {
        return totalProfit;
    }

    /**
     * Sets the total profit.
     *
     * @param totalProfit total profit
     */
    public void setTotalProfit(double totalProfit) {
        this.totalProfit = totalProfit;
    }
}