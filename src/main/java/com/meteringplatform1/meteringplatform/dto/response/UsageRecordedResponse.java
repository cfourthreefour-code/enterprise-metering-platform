package com.meteringplatform1.meteringplatform.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for usage recording operation
 * Includes quota status feedback for immediate client notification
 */
public record UsageRecordedResponse(
        UUID eventId,
        String tenantId,
        Integer unitsConsumed,
        BigDecimal costEur,
        String status,      // success, quota_warning, quota_exceeded
        String message
) {
}
