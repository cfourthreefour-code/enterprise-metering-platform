package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/**
 * Request DTO for creating a billing cycle
 */
public record CreateBillingCycleRequest(
        @NotBlank(message = "Tenant ID is required")
        String tenantId,

        @NotNull(message = "Period start date is required")
        LocalDate periodStart,

        @NotNull(message = "Period end date is required")
        LocalDate periodEnd,

        @Pattern(regexp = "draft|issued|paid|overdue",
                message = "Invoice status must be one of: draft, issued, paid, overdue")
        String invoiceStatus,

        String invoiceNumber
) {
    public CreateBillingCycleRequest {
        // Default invoice status to draft if not provided
        if (invoiceStatus == null || invoiceStatus.isBlank()) {
            invoiceStatus = "draft";
        }
    }
}
