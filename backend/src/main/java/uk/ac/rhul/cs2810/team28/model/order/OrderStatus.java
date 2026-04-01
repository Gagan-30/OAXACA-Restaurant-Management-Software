package uk.ac.rhul.cs2810.team28.model.order;

/**
 * Enum representing the status of an order.
 */
public enum OrderStatus {
    ACCEPT_PENDING,
    PENDING,
    IN_PROGRESS,
    READY,
    READY_TO_PAY,
    SERVED,
    CANCELLED,
    REDO_REQUESTED,
    REDONE
}
