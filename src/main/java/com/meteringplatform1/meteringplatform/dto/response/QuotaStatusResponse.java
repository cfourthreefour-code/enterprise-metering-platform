package com.meteringplatform1.meteringplatform.dto.response;

/**
 * Response DTO for quota check results
 * Used to provide immediate feedback on quota status
 */
public record QuotaStatusResponse(
        String status,          // ok, warning, exceeded
        String message,
        Integer currentUsage,
        Integer limit,
        Double percentageUsed   // Percentage for dashboards
) {
    public QuotaStatusResponse {
        // Calculate percentage if not provided
        if (percentageUsed == null && limit != null && limit > 0) {
            percentageUsed = currentUsage != null ? (currentUsage * 100.0 / limit) : 0.0;
        } else if (percentageUsed == null) {
            percentageUsed = 0.0;
        }
    }
}
