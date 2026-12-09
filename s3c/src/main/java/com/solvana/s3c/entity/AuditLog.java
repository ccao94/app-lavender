package com.solvana.s3c.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_occurred_at", columnList = "occurred_at"),
    @Index(name = "idx_audit_actor_id", columnList = "actor_id"),
    @Index(name = "idx_audit_target", columnList = "target_type, target_id")
})
public class AuditLog {

    public static final String SYSTEM_ACTOR_EMAIL = "SYSTEM";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "actor_id", updatable = false)
    private Long actorId;

    @Column(name = "actor_email", nullable = false, updatable = false)
    private String actorEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_role", updatable = false)
    private Role actorRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, updatable = false)
    private AuditAction action;

    @Column(name = "target_type", updatable = false)
    private String targetType;

    @Column(name = "target_id", updatable = false)
    private Long targetId;

    @Column(name = "details", columnDefinition = "TEXT", updatable = false)
    private String details;

    protected AuditLog() {}

    private AuditLog(Builder builder) {
        if (builder.actorEmail == null || builder.actorEmail.isBlank()) {
            throw new IllegalArgumentException("actorEmail is required");
        }
        this.id = builder.id;
        this.occurredAt = Objects.requireNonNull(builder.occurredAt, "occurredAt is required");
        this.actorId = builder.actorId;
        this.actorEmail = builder.actorEmail;
        this.actorRole = builder.actorRole;
        this.action = Objects.requireNonNull(builder.action, "action is required");
        this.targetType = builder.targetType;
        this.targetId = builder.targetId;
        this.details = builder.details;
    }
    
    // Getters (no setters to ensure immutability) 

    public Long getId() { return id; }
    public Instant getOccurredAt() { return occurredAt; }
    public Long getActorId() { return actorId; }
    public String getActorEmail() { return actorEmail; }
    public Role getActorRole() { return actorRole; }
    public AuditAction getAction() { return action; }
    public String getTargetType() { return targetType; }
    public Long getTargetId() { return targetId; }
    public String getDetails() { return details; }

    // Builder pattern for constructing AuditLog instances
    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private Instant occurredAt;
        private Long actorId;
        private String actorEmail;
        private Role actorRole;
        private AuditAction action;
        private String targetType;
        private Long targetId;
        private String details;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder occurredAt(Instant occurredAt) { this.occurredAt = occurredAt; return this; }
        public Builder actorId(Long actorId) { this.actorId = actorId; return this; }
        public Builder actorEmail(String actorEmail) { this.actorEmail = actorEmail; return this; }
        public Builder actorRole(Role actorRole) { this.actorRole = actorRole; return this; }
        public Builder action(AuditAction action) { this.action = action; return this; }
        public Builder targetType(String targetType) { this.targetType = targetType; return this; }
        public Builder targetId(Long targetId) { this.targetId = targetId; return this; }
        public Builder details(String details) { this.details = details; return this; }

        public AuditLog build() { return new AuditLog(this); }
    }
}