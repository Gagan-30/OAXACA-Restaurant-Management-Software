package uk.ac.rhul.cs2810.team28.dto;

import uk.ac.rhul.cs2810.team28.model.order.Order;
import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) for orders.
 */
public class OrderDTO {

    private Long id;
    private Integer tableNumber;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
    private Double totalPrice;
    private String waiterName;
    private int itemCount;

    /**
     * Creates a new order DTO.
     */
    public OrderDTO() {
    }

    /**
     * Constructor for creating a new order DTO from an Order entity.
     *
     * @param order Order entity
     */
    public OrderDTO(Order order) {
        this.id = order.getId();
        this.tableNumber = order.getTableNumber();
        this.status = order.getOrderStatus() != null ? order.getOrderStatus().name() : null;
        this.createdAt = order.getCreatedAt();
        this.lastUpdated = order.getUpdatedAt();
        this.totalPrice = order.getTotalPrice();
        this.waiterName = order.getUser() != null ? order.getUser().getName() : null;
        this.itemCount = order.getOrderItems() != null ? order.getOrderItems().size() : 0;
    }

    /**
     * Gets the order ID.
     *
     * @return order ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the order ID.
     *
     * @param id order ID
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
     * Gets the order status.
     *
     * @return order status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the order status.
     *
     * @param status order status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the creation timestamp.
     *
     * @return creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp.
     *
     * @param createdAt creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
     * Gets the total price.
     *
     * @return total price
     */
    public Double getTotalPrice() {
        return totalPrice;
    }

    /**
     * Sets the total price.
     *
     * @param totalPrice total price
     */
    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * Gets the waiter name.
     *
     * @return waiter name
     */
    public String getWaiterName() {
        return waiterName;
    }

    /**
     * Sets the waiter name.
     *
     * @param waiterName waiter name
     */
    public void setWaiterName(String waiterName) {
        this.waiterName = waiterName;
    }

    /**
     * Gets the item count.
     *
     * @return item count
     */
    public int getItemCount() {
        return itemCount;
    }

    /**
     * Sets the item count.
     *
     * @param itemCount item count
     */
    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}