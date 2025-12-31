package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request DTO for creating a quota limit
 */
public record CreateQuotaLimitRequest(
        @NotBlank(message = "Tenant ID is required")
        String tenantId,

        @NotBlank(message = "Service name is required")
        String serviceName,

        @NotNull(message = "Monthly limit is required")
        @Positive(message = "Monthly limit must be positive")
        Integer monthlyLimit,

        @Min(value = 1, message = "Daily limit must be positive if provided")
        Integer dailyLimit,

        @Min(value = 0, message = "Warning threshold must be non-negative")
        Integer warningThreshold,

        Boolean isActive
) {
    public CreateQuotaLimitRequest {
        // Default isActive to true if not provided
        if (isActive == null) {
            isActive = true;
        }
        // Default warning threshold to 80% of monthly limit if not provided
        if (warningThreshold == null && monthlyLimit != null) {
            warningThreshold = (int) (monthlyLimit * 0.8);
        }
    }
}
