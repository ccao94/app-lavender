package com.solvana.s3c.entity;

// Lifecycle of an alert: OPEN -> ACKNOWLEDGED -> CLOSED (no step can be skipped)
// We kept the statuses of the class diagram, not the 4 statuses of the UC5 document
public enum AlertStatus {
    OPEN,
    ACKNOWLEDGED,
    CLOSED
}
