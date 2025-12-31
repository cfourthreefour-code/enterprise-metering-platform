package com.meteringplatform1.meteringplatform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Tenant entity - Foundation of multi-tenancy
 * 
 * This entity represents a tenant (customer) in the metering platform.
 * Every other entity references tenant_id to ensure complete data isolation.
 */
@Entity
@Table(name = "tenants", 
       indexes = {
           @Index(name = "idx_tenants_tier", columnList = "tier"),
           @Index(name = "idx_tenants_status", columnList = "status")
       })
public class Tenant {

    @Id
    @Column(name = "tenant_id", length = 50, unique = true, nullable = false)
    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @Column(name = "tenant_name", nullable = false, length = 100)
    @NotBlank(message = "Tenant name is required")
    private String tenantName;

    @Column(name = "tier", nullable = false, length = 20)
    @NotBlank(message = "Tier is required")
    @Pattern(regexp = "starter|professional|enterprise", 
             message = "Tier must be one of: starter, professional, enterprise")
    private String tier;

    @Column(name = "status", length = 20)
    @Pattern(regexp = "active|suspended|trial", 
             message = "Status must be one of: active, suspended, trial")
    private String status;

    @Column(name = "contact_email", length = 255)
    @Email(message = "Contact email must be a valid email address")
    private String contactEmail;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    // Relationships
    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UsageEvent> usageEvents = new ArrayList<>();

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuotaLimit> quotaLimits = new ArrayList<>();

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillingCycle> billingCycles = new ArrayList<>();

    // Constructors
    public Tenant() {
        this.status = "active";
    }

    public Tenant(String tenantId, String tenantName, String tier) {
        this();
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.tier = tier;
    }

    // Getters and Setters
    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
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

    // Relationship getters and setters
    public List<UsageEvent> getUsageEvents() {
        return usageEvents;
    }

    public void setUsageEvents(List<UsageEvent> usageEvents) {
        this.usageEvents = usageEvents;
    }

    public List<QuotaLimit> getQuotaLimits() {
        return quotaLimits;
    }

    public void setQuotaLimits(List<QuotaLimit> quotaLimits) {
        this.quotaLimits = quotaLimits;
    }

    public List<BillingCycle> getBillingCycles() {
        return billingCycles;
    }

    public void setBillingCycles(List<BillingCycle> billingCycles) {
        this.billingCycles = billingCycles;
    }
}
