package com.meteringplatform1.meteringplatform.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for billing cycle information
 */
public record BillingCycleResponse(
        UUID cycleId,
        String tenantId,
        LocalDate periodStart,
        LocalDate periodEnd,
        Integer totalUnits,
        BigDecimal totalCostEur,
        Integer eventCount,
        String invoiceStatus,
        String invoiceNumber,
        Instant generatedAt,
        Instant updatedAt
) {
}
