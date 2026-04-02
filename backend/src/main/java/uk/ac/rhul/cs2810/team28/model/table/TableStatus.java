package uk.ac.rhul.cs2810.team28.model.table;

/**
 * Enum representing the status of a table.
 */
public enum TableStatus {
    AVAILABLE,
    OCCUPIED,
    ORDERING,
    WAITING_FOR_FOOD,
    READY_TO_PAY,
    CLEANING,
    RESERVED
}