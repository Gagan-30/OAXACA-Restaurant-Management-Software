package uk.ac.rhul.cs2810.team28.dto;

/**
 * Data Transfer Object (DTO) for manager dashboard events.
 */
public class ManagerDashboardEvent {

    private String eventType;
    private String message;
    private Long orderId;
    private Integer tableNumber;

    /**
     * Constructor for creating a new manager dashboard event DTO.
     */
    public ManagerDashboardEvent() {
    }

    /**
     * Creates a new manager dashboard event DTO with event type, message, order ID,
     * and table number.
     *
     * @param eventType   type of event
     * @param message     event message
     * @param orderId     order ID
     * @param tableNumber table number
     */
    public ManagerDashboardEvent(String eventType, String message, Long orderId, Integer tableNumber) {
        this.eventType = eventType;
        this.message = message;
        this.orderId = orderId;
        this.tableNumber = tableNumber;
    }

    /**
     * Gets the event type.
     *
     * @return event type
     */
    public String getEventType() {
        return eventType;
    }

    /**
     * Sets the event type.
     *
     * @param eventType event type
     */
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
     * Gets the event message.
     *
     * @return event message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the event message.
     *
     * @param message event message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the order ID.
     *
     * @return order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID.
     *
     * @param orderId order ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

}
