package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.response.QuotaLimitResponse;

import java.util.List;

/**
 * Service interface for quota limit management
 */
public interface QuotaLimitService {

    /**
     * Create a new quota limit
     */
    QuotaLimitResponse createQuotaLimit(CreateQuotaLimitRequest request);

    /**
     * Get quota limit by tenant and service
     */
    QuotaLimitResponse getQuotaLimit(String tenantId, String serviceName);

    /**
     * Update an existing quota limit
     */
    QuotaLimitResponse updateQuotaLimit(String tenantId, String serviceName, UpdateQuotaLimitRequest request);

    /**
     * Delete a quota limit
     */
    void deleteQuotaLimit(String tenantId, String serviceName);

    /**
     * Get all quota limits for a tenant
     */
    List<QuotaLimitResponse> getQuotaLimitsByTenant(String tenantId);

    /**
     * Get all active quota limits for a tenant
     */
    List<QuotaLimitResponse> getActiveQuotaLimitsByTenant(String tenantId);
}
