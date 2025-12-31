package com.meteringplatform.model.dto;

public class QuotaStatus {

    private String status;
    private String message;
    private Integer currentUsage;
    private Integer limit;

    public QuotaStatus(String status, String message, Integer currentUsage, Integer limit) {
        this.status       = status;
        this.message      = message;
        this.currentUsage = currentUsage;
        this.limit        = limit;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) { this.message = message; }


    public Integer getCurrentUsage() { return currentUsage; }
    public void setCurrentUsage(Integer currentUsage) { this.currentUsage = currentUsage; }

    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
}
