package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Table Status
 */
public class TableStatusDTO {

    private Long id;
    private Integer tableNumber;
    private String status;
    private Long currentOrderId;
    private Integer capacity;
    private String section;
    private Integer currentGuests;
    private String assignedWaiterName;
    private LocalDateTime lastUpdated;

    /**
     * Default constructor for creating a new empty table status DTO.
     */
    public TableStatusDTO() {
    }

    /**
     * Constructor for creating a new table status DTO from a RestaurantTable entity.
     *
     * @param table RestaurantTable entity
     */
    public TableStatusDTO(RestaurantTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.status = table.getTableStatus() != null ? table.getTableStatus().name() : "AVAILABLE";
        this.currentOrderId = table.getCurrentOrderId();
        this.capacity = table.getCapacity();
        this.section = table.getSection();
        this.currentGuests = table.getCurrentGuests();
        this.assignedWaiterName = table.getAssignedWaiter() != null ? table.getAssignedWaiter().getName() : null;
        this.lastUpdated = table.getLastUpdated();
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
     * Gets the table status.
     *
     * @return table status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the table status.
     *
     * @param status table status
     */
    public void setStatus(String status) {
        this.status = status;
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
     * Gets the current number of guests.
     *
     * @return current number of guests
     */
    public Integer getCurrentGuests() {
        return currentGuests;
    }

    /**
     * Sets the current number of guests.
     *
     * @param currentGuests current number of guests
     */
    public void setCurrentGuests(Integer currentGuests) {
        this.currentGuests = currentGuests;
    }

    /**
     * Gets the assigned waiter name.
     *
     * @return assigned waiter name
     */
    public String getAssignedWaiterName() {
        return assignedWaiterName;
    }

    /**
     * Sets the assigned waiter name.
     *
     * @param assignedWaiterName assigned waiter name
     */
    public void setAssignedWaiterName(String assignedWaiterName) {
        this.assignedWaiterName = assignedWaiterName;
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
}