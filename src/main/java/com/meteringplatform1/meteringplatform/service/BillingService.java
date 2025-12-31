package com.meteringplatform1.meteringplatform.service;

import java.math.BigDecimal;

/**
 * Service interface for billing and pricing calculations
 */
public interface BillingService {

    /**
     * Calculate cost based on consumption and tenant tier
     * 
     * @param tenantId The tenant identifier
     * @param serviceName The service being consumed (api, storage, compute)
     * @param units Number of units consumed
     * @return Calculated cost in EUR
     */
    BigDecimal calculateCost(String tenantId, String serviceName, Integer units);

    /**
     * Get effective unit price for a tenant and service
     * This is the price per unit after applying tier-based discounts
     * 
     * @param tenantId The tenant identifier
     * @param serviceName The service name
     * @return Unit price in EUR
     */
    BigDecimal getUnitPrice(String tenantId, String serviceName);

    /**
     * Get base rate for a service type (before tier discounts)
     * 
     * @param serviceName The service name
     * @return Base rate per unit in EUR
     */
    BigDecimal getBaseRate(String serviceName);
}
