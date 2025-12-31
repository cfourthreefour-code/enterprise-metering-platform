package com.meteringplatform1.meteringplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * BillingCycle entity - Invoice aggregation
 * 
 * This entity represents a billing cycle (invoice period) for a tenant.
 * Aggregates usage events into billable periods with invoice status tracking.
 */
@Entity
@Table(name = "billing_cycles",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_billing_tenant_period", 
                           columnNames = {"tenant_id", "period_start", "period_end"})
       },
       indexes = {
           @Index(name = "idx_billing_tenant_period", columnList = "tenant_id, period_start"),
           @Index(name = "idx_billing_status", columnList = "invoice_status")
       })
public class BillingCycle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "cycle_id", updatable = false, nullable = false)
    private UUID cycleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_billing_cycle_tenant"))
    @NotNull(message = "Tenant is required")
    @JsonIgnore
    private Tenant tenant;

    @Column(name = "period_start", nullable = false)
    @NotNull(message = "Period start date is required")
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    @NotNull(message = "Period end date is required")
    private LocalDate periodEnd;

    @Column(name = "total_units", nullable = false)
    @NotNull(message = "Total units is required")
    @Min(value = 0, message = "Total units must be non-negative")
    private Integer totalUnits;

    @Column(name = "total_cost_eur", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Total cost is required")
    @Min(value = 0, message = "Total cost must be non-negative")
    private BigDecimal totalCostEur;

    @Column(name = "event_count", nullable = false)
    @NotNull(message = "Event count is required")
    @Min(value = 0, message = "Event count must be non-negative")
    private Integer eventCount;

    @Column(name = "invoice_status", length = 20, nullable = false)
    @NotBlank(message = "Invoice status is required")
    @Pattern(regexp = "draft|issued|paid|overdue", 
             message = "Invoice status must be one of: draft, issued, paid, overdue")
    private String invoiceStatus;

    @Column(name = "invoice_number", length = 50, unique = true)
    private String invoiceNumber;

    @Column(name = "generated_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant generatedAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    // Constructors
    public BillingCycle() {
        this.invoiceStatus = "draft";
        this.totalUnits = 0;
        this.totalCostEur = BigDecimal.ZERO;
        this.eventCount = 0;
    }

    public BillingCycle(Tenant tenant, LocalDate periodStart, LocalDate periodEnd) {
        this();
        this.tenant = tenant;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }

    // Getters and Setters
    public UUID getCycleId() {
        return cycleId;
    }

    public void setCycleId(UUID cycleId) {
        this.cycleId = cycleId;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public Integer getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(Integer totalUnits) {
        this.totalUnits = totalUnits;
    }

    public BigDecimal getTotalCostEur() {
        return totalCostEur;
    }

    public void setTotalCostEur(BigDecimal totalCostEur) {
        this.totalCostEur = totalCostEur;
    }

    public Integer getEventCount() {
        return eventCount;
    }

    public void setEventCount(Integer eventCount) {
        this.eventCount = eventCount;
    }

    public String getInvoiceStatus() {
        return invoiceStatus;
    }

    public void setInvoiceStatus(String invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
