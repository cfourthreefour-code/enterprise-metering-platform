package com.meteringplatform1.meteringplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * UsageEvent entity - Core metering record
 * 
 * This entity stores individual usage events for consumption tracking.
 * Each event records the units consumed, cost, and unit price at the time of the event.
 */
@Entity
@Table(name = "usage_events",
       indexes = {
           @Index(name = "idx_usage_tenant_timestamp", columnList = "tenant_id, event_timestamp"),
           @Index(name = "idx_usage_service", columnList = "service_name"),
           @Index(name = "idx_usage_timestamp", columnList = "event_timestamp")
       })
public class UsageEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "event_id", updatable = false, nullable = false)
    private UUID eventId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_usage_event_tenant"))
    @NotNull(message = "Tenant is required")
    @JsonIgnore
    private Tenant tenant;

    @Column(name = "service_name", nullable = false, length = 50)
    @NotBlank(message = "Service name is required")
    private String serviceName;

    @Column(name = "units_consumed", nullable = false)
    @NotNull(message = "Units consumed is required")
    @Positive(message = "Units consumed must be positive")
    private Integer unitsConsumed;

    @Column(name = "cost_eur", nullable = false, precision = 10, scale = 4)
    @NotNull(message = "Cost is required")
    @Min(value = 0, message = "Cost must be non-negative")
    private BigDecimal costEur;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 6)
    @NotNull(message = "Unit price is required")
    @Min(value = 0, message = "Unit price must be non-negative")
    private BigDecimal unitPrice;

    @Column(name = "operation", length = 100)
    private String operation;

    @Column(name = "user_id", length = 50)
    private String userId;

    @Column(name = "event_timestamp", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant eventTimestamp;

    // Constructors
    public UsageEvent() {
    }

    public UsageEvent(Tenant tenant, String serviceName, Integer unitsConsumed,
                      BigDecimal unitPrice, String operation) {
        this.tenant = tenant;
        this.serviceName = serviceName;
        this.unitsConsumed = unitsConsumed;
        this.unitPrice = unitPrice;
        this.operation = operation;
        this.costEur = unitPrice.multiply(BigDecimal.valueOf(unitsConsumed));
    }

    // Getters and Setters
    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Integer getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(Integer unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
        // Recalculate cost if unit price is set
        if (this.unitPrice != null && unitsConsumed != null) {
            this.costEur = this.unitPrice.multiply(BigDecimal.valueOf(unitsConsumed));
        }
    }

    public BigDecimal getCostEur() {
        return costEur;
    }

    public void setCostEur(BigDecimal costEur) {
        this.costEur = costEur;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // Recalculate cost if units consumed is set
        if (this.unitsConsumed != null && unitPrice != null) {
            this.costEur = unitPrice.multiply(BigDecimal.valueOf(this.unitsConsumed));
        }
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Instant getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(Instant eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }
}
