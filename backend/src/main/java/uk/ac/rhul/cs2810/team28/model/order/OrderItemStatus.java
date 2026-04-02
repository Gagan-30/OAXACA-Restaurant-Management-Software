package uk.ac.rhul.cs2810.team28.model.order;

/**
 * Enum representing the status of an order item.
 */
public enum OrderItemStatus {
    PENDING,
    IN_PROGRESS,
    READY,
    CANCELLED,
    REDO_REQUESTED,
    REDONE
}
