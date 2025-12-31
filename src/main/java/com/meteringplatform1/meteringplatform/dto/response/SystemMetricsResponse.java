package com.meteringplatform1.meteringplatform.dto.response;

import java.math.BigDecimal;

/**
 * Response DTO for system-wide metrics
 */
public record SystemMetricsResponse(
        Long totalEvents,
        Long totalUnits,
        BigDecimal totalRevenue,
        Long activeTenants
) {
}
