package com.meteringplatform1.meteringplatform.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for invoice information
 * Used for invoice generation and display
 */
public record InvoiceResponse(
        String tenantId,
        String tenantName,
        LocalDate periodStart,
        LocalDate periodEnd,
        Integer totalUnits,
        BigDecimal totalCost,
        Integer eventCount,
        String tier
) {
}
