package com.meteringplatform1.meteringplatform.dto.response;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for quota limit information
 */
public record QuotaLimitResponse(
        UUID limitId,
        String tenantId,
        String serviceName,
        Integer monthlyLimit,
        Integer dailyLimit,
        Integer warningThreshold,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {
}
