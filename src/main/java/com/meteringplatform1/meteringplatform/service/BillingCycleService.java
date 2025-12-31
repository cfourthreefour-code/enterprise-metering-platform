package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.response.BillingCycleResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for billing cycle management
 */
public interface BillingCycleService {

    /**
     * Create a new billing cycle
     */
    BillingCycleResponse createBillingCycle(CreateBillingCycleRequest request);

    /**
     * Get billing cycle by ID
     */
    BillingCycleResponse getBillingCycleById(UUID cycleId);

    /**
     * Update an existing billing cycle
     */
    BillingCycleResponse updateBillingCycle(UUID cycleId, UpdateBillingCycleRequest request);

    /**
     * Delete a billing cycle
     */
    void deleteBillingCycle(UUID cycleId);

    /**
     * Get all billing cycles for a tenant
     */
    List<BillingCycleResponse> getBillingCyclesByTenant(String tenantId);

    /**
     * Get billing cycle for a specific period
     */
    BillingCycleResponse getBillingCycleByPeriod(String tenantId, LocalDate periodStart, LocalDate periodEnd);

    /**
     * Generate billing cycle from usage events for a period
     */
    BillingCycleResponse generateBillingCycle(String tenantId, LocalDate periodStart, LocalDate periodEnd);
}
