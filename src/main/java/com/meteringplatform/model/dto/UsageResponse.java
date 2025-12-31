package com.meteringplatform.model.dto;

import java.math.BigDecimal;

public class UsageResponse {

    private Long eventId;
    private String tenantId;
    private Integer unitsConsumed;
    private BigDecimal costEur;
    private String status;
    private String message;

    public UsageResponse() {
    }

    public UsageResponse(Long eventId, String tenantId, Integer unitsConsumed,
                         BigDecimal costEur, String status, String message) {
        this.eventId = eventId;
        this.tenantId = tenantId;
        this.unitsConsumed = unitsConsumed;
        this.costEur =costEur;
        this.status = status;

        this.message = message;
    }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public Integer getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(Integer unitsConsumed) { this.unitsConsumed = unitsConsumed; }


    public BigDecimal getCostEur() { return costEur; }
    public void setCostEur(BigDecimal costEur) { this.costEur = costEur; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
