package com.meteringplatform.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvoiceDTO {

    private String tenantId;
    private String tenantName;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer totalUnits;
    private BigDecimal totalCost;
    private Integer eventCount;
    private String tier;

    public InvoiceDTO(String tenantId, String tenantName, LocalDate periodStart,
                      LocalDate periodEnd, Long totalUnits, BigDecimal totalCost,
                      Long eventCount, String tier) {
        this.tenantId    = tenantId;
        this.tenantName  = tenantName;
        this.periodStart = periodStart;
        this.periodEnd   = periodEnd;
        this.totalUnits = totalUnits != null ? totalUnits.intValue() : 0;
        this.totalCost = totalCost != null ? totalCost : BigDecimal.ZERO;
        this.eventCount = eventCount != null ? eventCount.intValue() : 0;
        this.tier = tier;
    }


    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }

    public Integer getTotalUnits() { return totalUnits; }
    public void setTotalUnits(Integer totalUnits) { this.totalUnits = totalUnits; }

    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }


    public Integer getEventCount() { return eventCount; }
    public void setEventCount(Integer eventCount) { this.eventCount = eventCount; }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
}
