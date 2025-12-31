package com.meteringplatform1.meteringplatform.dto.response;

import java.util.List;

/**
 * Response DTO for paginated list of usage events
 */
public record UsageEventListResponse(
        List<UsageEventResponse> events,
        int totalElements,
        int totalPages,
        int currentPage,
        int pageSize,
        boolean hasNext,
        boolean hasPrevious
) {
}
