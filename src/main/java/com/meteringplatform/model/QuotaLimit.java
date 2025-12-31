package com.meteringplatform.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quota_limits")
public class QuotaLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "limit_id")
    private Integer limitId;

    @Column(name = "tenant_id", nullable = false, length = 50)
    private String tenantId;

    @Column(name = "service_name", nullable = false, length = 50)
    private String serviceName;

    @Column(name = "monthly_limit", nullable = false)
    private Integer monthlyLimit;

    @Column(name = "daily_limit") private Integer dailyLimit;

    @Column(name = "warning_threshold")
    private Integer warningThreshold;

    @Column(name = "is_active")
    private Boolean isActive;

    public QuotaLimit() {
        this.isActive = true;
    }

    public QuotaLimit(String tenantId, String serviceName, Integer monthlyLimit) {
        this();
        this.tenantId         = tenantId;
        this.serviceName      = serviceName;
        this.monthlyLimit     = monthlyLimit;
        this.warningThreshold = (int) (monthlyLimit * 0.8); // default warning at 80% usage
    }

    public Integer getLimitId() { return limitId; }
    public void setLimitId(Integer limitId) { this.limitId = limitId; }

    public String getTenantId() {
        return tenantId;
    }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public Integer getMonthlyLimit() { return monthlyLimit; }
    public void setMonthlyLimit(Integer monthlyLimit) { this.monthlyLimit = monthlyLimit; }


    public Integer getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(Integer dailyLimit) { this.dailyLimit = dailyLimit; }

    public Integer getWarningThreshold() { return warningThreshold; }
    public void setWarningThreshold(Integer warningThreshold) { this.warningThreshold = warningThreshold; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
