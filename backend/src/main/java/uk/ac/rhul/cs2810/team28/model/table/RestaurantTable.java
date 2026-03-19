package uk.ac.rhul.cs2810.team28.model.table;

import jakarta.persistence.*;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.user.User;
import java.time.LocalDateTime;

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
    
    // New manager dashboard fields
    @Enumerated(EnumType.STRING)
    @Column(name = "table_status")
    private TableStatus tableStatus = TableStatus.AVAILABLE;

    @Column(name = "current_order_id")
    private Long currentOrderId;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    // Constructors
    public RestaurantTable() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    public RestaurantTable(Integer tableNumber, Integer capacity, String section) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.section = section;
        this.tableStatus = TableStatus.AVAILABLE;
        this.lastUpdated = LocalDateTime.now();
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
        this.lastUpdated = LocalDateTime.now();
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
    
    // New getters / setters specific to TableStatus
    public TableStatus getTableStatus() {
        return tableStatus;
    }

    public void setTableStatus(TableStatus tableStatus) {
        this.tableStatus = tableStatus;
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getCurrentOrderId() {
        return currentOrderId;
    }

    public void setCurrentOrderId(Long currentOrderId) {
        this.currentOrderId = currentOrderId;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    // New order status update method
    public void updateStatusFromOrder(Order order) {
        if (order == null) {
            this.tableStatus = TableStatus.AVAILABLE;
            this.currentOrderId = null;
            this.occupied = false;
            this.lastUpdated = LocalDateTime.now();
            return;
        }
        
        this.currentOrderId = order.getId();
        this.occupied = true;
        
        switch (order.getOrderStatus()) {
            case ACCEPT_PENDING:
            case PENDING:
                this.tableStatus = TableStatus.ORDERING;
                break;
            case IN_PROGRESS:
                this.tableStatus = TableStatus.WAITING_FOR_FOOD;
                break;
            case READY:
            case REDONE:
                this.tableStatus = TableStatus.WAITING_FOR_FOOD;
                break;
            case SERVED:
                this.tableStatus = TableStatus.READY_TO_PAY;
                break;
            case CANCELLED:
            case REDO_REQUESTED:
                this.tableStatus = TableStatus.OCCUPIED;
                break;
            default:
                this.tableStatus = TableStatus.OCCUPIED;
        }
        
        this.lastUpdated = LocalDateTime.now();
    }
    
    // New enum TableStatus inside RestaurantTable for efficiency
    public enum TableStatus {
        AVAILABLE,
        OCCUPIED,
        ORDERING,
        WAITING_FOR_FOOD,
        READY_TO_PAY,
        CLEANING,
        RESERVED
    }
}