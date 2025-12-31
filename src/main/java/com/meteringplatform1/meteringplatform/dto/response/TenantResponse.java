package com.meteringplatform1.meteringplatform.dto.response;

import java.time.Instant;

/**
 * Response DTO for tenant information
 * Excludes sensitive data and internal relationships
 */
public record TenantResponse(
        String tenantId,
        String tenantName,
        String tier,
        String status,
        String contactEmail,
        Instant createdAt,
        Instant updatedAt
) {
}
