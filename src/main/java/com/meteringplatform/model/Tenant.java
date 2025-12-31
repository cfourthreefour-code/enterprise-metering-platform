package com.meteringplatform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tenants")
public class Tenant {

    @Id @Column(name = "tenant_id", length = 50)
    private String tenantId;

    @Column(name = "tenant_name", nullable = false, length = 100)
    private String tenantName;

    @Column(name = "tier", nullable = false, length = 20)
    private String tier; // starter, professional, enterprise

    @Column(name = "status", length = 20)
    private String status; // active, suspended, trial

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Tenant() {
        this.status = "active";
        this.createdAt =LocalDateTime.now();
    }

    public Tenant(String tenantId, String tenantName, String tier) {
        this();
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.tier = tier;
    }


    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
