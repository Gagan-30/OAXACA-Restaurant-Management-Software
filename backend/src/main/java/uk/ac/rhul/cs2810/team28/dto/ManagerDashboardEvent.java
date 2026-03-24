package uk.ac.rhul.cs2810.team28.dto;

public class ManagerDashboardEvent {
	
	private String eventType;
    private String message;
    private Long orderId;
    private Integer tableNumber;

    public ManagerDashboardEvent() {
    }

    public ManagerDashboardEvent(String eventType, String message, Long orderId, Integer tableNumber) {
        this.eventType = eventType;
        this.message = message;
        this.orderId = orderId;
        this.tableNumber = tableNumber;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

}
