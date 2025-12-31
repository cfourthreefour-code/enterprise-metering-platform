package com.meteringplatform1.meteringplatform.exception;

/**
 * Exception thrown when quota limit is exceeded
 * Extends BusinessLogicException for specific quota-related errors
 */
public class QuotaExceededException extends BusinessLogicException {

    private final String tenantId;
    private final String serviceName;
    private final Integer limit;
    private final Integer usage;

    public QuotaExceededException(String message) {
        super(message, "QUOTA_EXCEEDED");
        this.tenantId = null;
        this.serviceName = null;
        this.limit = null;
        this.usage = null;
    }

    public QuotaExceededException(String tenantId, String serviceName, Integer limit, Integer usage) {
        super(String.format("Quota exceeded for tenant '%s' and service '%s'. Limit: %d, Usage: %d",
                tenantId, serviceName, limit, usage), "QUOTA_EXCEEDED");
        this.tenantId = tenantId;
        this.serviceName = serviceName;
        this.limit = limit;
        this.usage = usage;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public Integer getLimit() {
        return limit;
    }

    public Integer getUsage() {
        return usage;
    }
}
