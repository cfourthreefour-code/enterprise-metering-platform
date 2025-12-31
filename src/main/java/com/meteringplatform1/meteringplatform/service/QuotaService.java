package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.response.QuotaStatusResponse;

/**
 * Service interface for quota checking and validation
 */
public interface QuotaService {

    /**
     * Check if usage is within quota limits
     * Returns status: "ok", "warning", or "exceeded"
     * 
     * @param tenantId The tenant identifier
     * @param serviceName The service name
     * @param newUnits The new units to be consumed
     * @return QuotaStatusResponse with current status
     */
    QuotaStatusResponse checkQuota(String tenantId, String serviceName, Integer newUnits);
}
