package com.meteringplatform1.meteringplatform.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for usage event information
 */
public record UsageEventResponse(
        UUID eventId,
        String tenantId,
        String serviceName,
        Integer unitsConsumed,
        BigDecimal costEur,
        BigDecimal unitPrice,
        String operation,
        String userId,
        Instant eventTimestamp
) {
}
