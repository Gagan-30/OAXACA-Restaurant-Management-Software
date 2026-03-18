package uk.ac.rhul.cs2810.team28.model.table;

import jakarta.persistence.*;
import uk.ac.rhul.cs2810.team28.model.user.User;

@Entity
@Table(name = "restaurant_table")
public class RestaurantTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //database auto-generates primary key
    private Long id;
    
    @Column(name = "table_number", unique = true, nullable = false)
    private Integer tableNumber;
    
    @ManyToOne
    @JoinColumn(name = "assigned_waiter_id")
    private User assignedWaiter;
    
    @Column(name = "is_table_occupied")
    private boolean occupied = false;

    @Column(name = "current_guests", nullable = false)
    private Integer currentGuests = 0;
    
    @Column(name = "capacity")
    private Integer capacity;
    
    @Column(name = "section")
    private String section; // table sections

    @Column(name = "payment_requested", columnDefinition = "boolean default false")
    private Boolean paymentRequested = false;
    
    // Constructors
    public RestaurantTable() {}
    
    public RestaurantTable(Integer tableNumber, Integer capacity, String section) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.section = section;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public User getAssignedWaiter() {
        return assignedWaiter;
    }
    
    public void setAssignedWaiter(User assignedWaiter) {
        this.assignedWaiter = assignedWaiter;
    }
    
    public boolean isOccupied() {
        return occupied;
    }
    
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public Integer getCurrentGuests() {
        return currentGuests;
    }

    public void setCurrentGuests(Integer currentGuests) {
        this.currentGuests = currentGuests;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public String getSection() {
        return section;
    }
    
    public void setSection(String section) {
        this.section = section;
    }

    public boolean isPaymentRequested() {
        return paymentRequested != null && paymentRequested;
    }

    public void setPaymentRequested(Boolean paymentRequested) {
        this.paymentRequested = paymentRequested;
    }
}