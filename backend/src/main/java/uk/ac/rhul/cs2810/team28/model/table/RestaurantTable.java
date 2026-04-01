package uk.ac.rhul.cs2810.team28.model.table;

import jakarta.persistence.*;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.user.User;
import java.time.LocalDateTime;

/**
 * Represents a table in the restaurant.
 */
@Entity
@Table(name = "restaurant_table")
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // database auto-generates primary key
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

    @Enumerated(EnumType.STRING)
    @Column(name = "table_status")
    private TableStatus tableStatus = TableStatus.AVAILABLE;

    @Column(name = "payment_requested", columnDefinition = "boolean default false")
    private Boolean paymentRequested = false;

    @Column(name = "current_order_id")
    private Long currentOrderId;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    /**
     * Default constructor.
     */
    public RestaurantTable() {
    }

    /**
     * Constructs a new table with the fields.
     * 
     * @param tableNumber the table number
     * @param capacity    the table capacity
     * @param section     the table section
     */
    public RestaurantTable(Integer tableNumber, Integer capacity, String section) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.section = section;
        this.tableStatus = TableStatus.AVAILABLE;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Gets the table ID.
     * 
     * @return table ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the table ID.
     * 
     * @param id table ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the table number.
     * 
     * @return table number
     */
    public Integer getTableNumber() {
        return tableNumber;
    }

    /**
     * Sets the table number.
     * 
     * @param tableNumber table number
     */
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    /**
     * Gets the assigned waiter.
     * 
     * @return assigned waiter
     */
    public User getAssignedWaiter() {
        return assignedWaiter;
    }

    /**
     * Sets the assigned waiter.
     * 
     * @param assignedWaiter assigned waiter
     */
    public void setAssignedWaiter(User assignedWaiter) {
        this.assignedWaiter = assignedWaiter;
    }

    /**
     * Checks if the table is occupied.
     * 
     * @return true if the table is occupied, false otherwise
     */
    public boolean isOccupied() {
        return occupied;
    }

    /**
     * Sets the occupied status of the table.
     * 
     * @param occupied occupied status
     */
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    /**
     * Gets the current number of guests at the table.
     * 
     * @return current number of guests
     */
    public Integer getCurrentGuests() {
        return currentGuests;
    }

    /**
     * Sets the current number of guests at the table.
     * 
     * @param currentGuests current number of guests
     */
    public void setCurrentGuests(Integer currentGuests) {
        this.currentGuests = currentGuests;
    }

    /**
     * Gets the table capacity.
     * 
     * @return table capacity
     */
    public Integer getCapacity() {
        return capacity;
    }

    /**
     * Sets the table capacity.
     * 
     * @param capacity table capacity
     */
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    /**
     * Gets the table section.
     * 
     * @return table section
     */
    public String getSection() {
        return section;
    }

    /**
     * Sets the table section.
     * 
     * @param section table section
     */
    public void setSection(String section) {
        this.section = section;
    }

    /**
     * Checks if payment has been requested for the table.
     * 
     * @return true if payment has been requested, false otherwise
     */
    public boolean isPaymentRequested() {
        return paymentRequested != null && paymentRequested;
    }

    /**
     * Sets the payment requested status of the table.
     * 
     * @param paymentRequested payment requested status
     */
    public void setPaymentRequested(Boolean paymentRequested) {
        this.paymentRequested = paymentRequested;
    }

    /**
     * Gets the table status.
     * 
     * @return table status
     */
    public TableStatus getTableStatus() {
        return tableStatus;
    }

    /**
     * Sets the table status.
     * 
     * @param tableStatus table status
     */
    public void setTableStatus(TableStatus tableStatus) {
        this.tableStatus = tableStatus;
    }

    /**
     * Gets the current order ID.
     * 
     * @return current order ID
     */
    public Long getCurrentOrderId() {
        return currentOrderId;
    }

    /**
     * Sets the current order ID.
     * 
     * @param currentOrderId current order ID
     */
    public void setCurrentOrderId(Long currentOrderId) {
        this.currentOrderId = currentOrderId;
    }

    /**
     * Gets the last updated timestamp.
     * 
     * @return last updated timestamp
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Sets the last updated timestamp.
     * 
     * @param lastUpdated last updated timestamp
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Updates the table status based on the order status.
     * 
     * @param order the order to update the table status from
     */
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
        this.currentGuests = order.getGuestCount() != null ? order.getGuestCount() : 1;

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
}