package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateUsageEventRequest;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventListResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageRecordedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

/**
 * Service interface for usage metering operations
 */
public interface MeteringService {

    /**
     * Record a usage event
     * This is the main workflow that ties everything together
     */
    UsageRecordedResponse recordUsage(CreateUsageEventRequest request);

    /**
     * Get usage events for a tenant with pagination
     */
    UsageEventListResponse getUsageEvents(String tenantId, Pageable pageable);

    /**
     * Get usage events for a tenant within a date range
     */
    List<UsageEventResponse> getUsageEventsByDateRange(String tenantId, Instant start, Instant end);

    /**
     * Get usage events by service for a tenant
     */
    List<UsageEventResponse> getUsageEventsByService(String tenantId, String serviceName);
}
