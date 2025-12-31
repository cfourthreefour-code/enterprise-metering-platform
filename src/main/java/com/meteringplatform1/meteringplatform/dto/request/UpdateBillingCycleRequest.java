package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for updating an existing billing cycle
 * All fields are optional - only provided fields will be updated
 */
public record UpdateBillingCycleRequest(
        LocalDate periodStart,
        LocalDate periodEnd,
        Integer totalUnits,
        BigDecimal totalCostEur,
        Integer eventCount,

        @Pattern(regexp = "draft|issued|paid|overdue",
                message = "Invoice status must be one of: draft, issued, paid, overdue")
        String invoiceStatus,

        String invoiceNumber
) {
}
