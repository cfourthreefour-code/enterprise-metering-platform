package com.meteringplatform.model.dto;

public class MeterRequest {

    private String tenantId;
    private String serviceName;
    private Integer unitsConsumed;
    private String operation;
    private String userId;

    public MeterRequest() {
    }

    public String getTenantId() {
        return tenantId;
    }
    public void setTenantId(String tenantId) { this.tenantId= tenantId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }


    public Integer getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(Integer unitsConsumed) { this.unitsConsumed = unitsConsumed; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
