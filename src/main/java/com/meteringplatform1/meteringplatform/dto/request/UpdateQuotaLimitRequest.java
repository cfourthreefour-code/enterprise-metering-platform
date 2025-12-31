package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

/**
 * Request DTO for updating an existing quota limit
 * All fields are optional - only provided fields will be updated
 */
public record UpdateQuotaLimitRequest(
        @Positive(message = "Monthly limit must be positive")
        Integer monthlyLimit,

        @Min(value = 1, message = "Daily limit must be positive if provided")
        Integer dailyLimit,

        @Min(value = 0, message = "Warning threshold must be non-negative")
        Integer warningThreshold,

        Boolean isActive
) {
}
