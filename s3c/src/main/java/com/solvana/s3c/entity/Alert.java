package com.solvana.s3c.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "alert")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // STRING stores "LOW_STOCK" in the table instead of a number,
    // so adding a new value to the enum later does not break old rows
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertType type;

    @Column(nullable = false, length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // TODO: add the links of the class diagram (Alert -> Stock, Alert -> Shipment)
    // once the Stock and Shipment entities are pushed by the other blocks

    // JPA needs an empty constructor, protected so we don't use it by mistake
    protected Alert() {
    }

    // every new alert starts as OPEN, with the current date
    public Alert(AlertType type, String message) {
        this.type = type;
        this.message = message;
        this.status = AlertStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public AlertType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }
}
