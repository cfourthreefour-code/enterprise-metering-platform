package com.meteringplatform.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "usage_events")
public class UsageEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "tenant_id", nullable = false, length = 50)
    private String tenantId;

    @Column(name = "service_name", nullable = false, length = 50)
    private String serviceName;

    @Column(name = "units_consumed", nullable = false)
    private Integer unitsConsumed;

    @Column(name = "cost_eur", nullable = false, precision = 10, scale = 4)
    private BigDecimal costEur; // calculated at moment of usage to lock in price

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 6)
    private BigDecimal unitPrice;

    @Column(name = "operation", length = 100)
    private String operation;

    @Column(name = "user_id", length = 50) private String userId;

    @Column(name = "event_timestamp")
    private LocalDateTime eventTimestamp;

    public UsageEvent() {
        this.eventTimestamp = LocalDateTime.now();
    }

    public UsageEvent(String tenantId, String serviceName, Integer unitsConsumed,
                      BigDecimal unitPrice, String operation) {
        this();
        this.tenantId = tenantId;
        this.serviceName = serviceName;
        this.unitsConsumed = unitsConsumed;
        this.unitPrice = unitPrice;
        this.operation = operation;

        this.costEur = unitPrice.multiply(new BigDecimal(unitsConsumed));
    }

    public Long getEventId() {
        return eventId;
    }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }


    public Integer getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(Integer unitsConsumed) { this.unitsConsumed = unitsConsumed; }

    public BigDecimal getCostEur() { return costEur; }
    public void setCostEur(BigDecimal costEur) { this.costEur = costEur; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
