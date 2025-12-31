package com.meteringplatform1.meteringplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * QuotaLimit entity - Rate limiting configuration
 * 
 * This entity defines usage quotas for tenants and services.
 * Supports both monthly and daily limits with warning thresholds.
 */
@Entity
@Table(name = "quota_limits",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_quota_tenant_service", columnNames = {"tenant_id", "service_name"})
       },
       indexes = {
           @Index(name = "idx_quota_tenant", columnList = "tenant_id")
       })
public class QuotaLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "limit_id", updatable = false, nullable = false)
    private UUID limitId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quota_limit_tenant"))
    @NotNull(message = "Tenant is required")
    @JsonIgnore
    private Tenant tenant;

    @Column(name = "service_name", nullable = false, length = 50)
    @NotBlank(message = "Service name is required")
    private String serviceName;

    @Column(name = "monthly_limit", nullable = false)
    @NotNull(message = "Monthly limit is required")
    @Positive(message = "Monthly limit must be positive")
    private Integer monthlyLimit;

    @Column(name = "daily_limit")
    @Min(value = 1, message = "Daily limit must be positive if provided")
    private Integer dailyLimit;

    @Column(name = "warning_threshold")
    @Min(value = 0, message = "Warning threshold must be non-negative")
    private Integer warningThreshold;

    @Column(name = "is_active", nullable = false)
    @NotNull(message = "Active status is required")
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    // Constructors
    public QuotaLimit() {
        this.isActive = true;
    }

    public QuotaLimit(Tenant tenant, String serviceName, Integer monthlyLimit) {
        this();
        this.tenant = tenant;
        this.serviceName = serviceName;
        this.monthlyLimit = monthlyLimit;
        // Default warning threshold at 80% of monthly limit
        this.warningThreshold = (int) (monthlyLimit * 0.8);
    }

    // Getters and Setters
    public UUID getLimitId() {
        return limitId;
    }

    public void setLimitId(UUID limitId) {
        this.limitId = limitId;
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

    public Integer getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(Integer monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    public Integer getDailyLimit() {
        return dailyLimit;
    }

    public void setDailyLimit(Integer dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public Integer getWarningThreshold() {
        return warningThreshold;
    }

    public void setWarningThreshold(Integer warningThreshold) {
        this.warningThreshold = warningThreshold;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
