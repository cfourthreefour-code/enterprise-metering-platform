package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request DTO for recording usage events (also known as MeterRequest)
 * This is the primary input for the metering API
 */
public record CreateUsageEventRequest(
        @NotBlank(message = "Tenant ID is required")
        String tenantId,

        @NotBlank(message = "Service name is required")
        String serviceName,

        @NotNull(message = "Units consumed is required")
        @Positive(message = "Units consumed must be positive")
        Integer unitsConsumed,

        String operation,  // Optional description of the operation

        String userId      // Optional end-user identifier
) {
}
