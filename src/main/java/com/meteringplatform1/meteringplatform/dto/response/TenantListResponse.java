package com.meteringplatform1.meteringplatform.dto.response;

import java.util.List;

/**
 * Response DTO for paginated list of tenants
 */
public record TenantListResponse(
        List<TenantResponse> tenants,
        int totalElements,
        int totalPages,
        int currentPage,
        int pageSize,
        boolean hasNext,
        boolean hasPrevious
) {
}
