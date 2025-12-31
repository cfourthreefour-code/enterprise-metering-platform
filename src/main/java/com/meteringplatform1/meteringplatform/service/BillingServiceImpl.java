package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Billing Service - Core pricing calculations
 * 
 * This is the CORE business logic for interview discussion.
 * Demonstrates understanding of tiered pricing models used in SAP BTP.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final TenantRepository tenantRepository;

    // Base pricing per unit by service type (in EUR)
    // In production, these would typically come from a pricing configuration service
    private static final BigDecimal API_BASE_RATE = new BigDecimal("0.001");      // €0.001/call
    private static final BigDecimal STORAGE_BASE_RATE = new BigDecimal("0.05"); // €0.05/GB
    private static final BigDecimal COMPUTE_BASE_RATE = new BigDecimal("0.10"); // €0.10/hour

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateCost(String tenantId, String serviceName, Integer units) {
        log.debug("Calculating cost for tenant: {}, service: {}, units: {}", tenantId, serviceName, units);

        if (units == null || units <= 0) {
            log.warn("Invalid units value: {}. Returning zero cost.", units);
            return BigDecimal.ZERO;
        }

        // 1. Get base rate for service
        BigDecimal baseRate = getBaseRate(serviceName);

        // 2. Apply tier-based discount
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        BigDecimal tierMultiplier = getTierMultiplier(tenant.getTier());

        // 3. Calculate: units * baseRate * tierMultiplier
        BigDecimal cost = BigDecimal.valueOf(units)
                .multiply(baseRate)
                .multiply(tierMultiplier)
                .setScale(4, RoundingMode.HALF_UP);

        log.debug("Calculated cost: {} for {} units", cost, units);
        return cost;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getUnitPrice(String tenantId, String serviceName) {
        log.debug("Getting unit price for tenant: {}, service: {}", tenantId, serviceName);

        BigDecimal baseRate = getBaseRate(serviceName);

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElse(new Tenant(tenantId, "Unknown", "starter"));

        BigDecimal tierMultiplier = getTierMultiplier(tenant.getTier());

        BigDecimal unitPrice = baseRate.multiply(tierMultiplier)
                .setScale(6, RoundingMode.HALF_UP);

        log.debug("Unit price: {}", unitPrice);
        return unitPrice;
    }

    @Override
    public BigDecimal getBaseRate(String serviceName) {
        if (serviceName == null) {
            return API_BASE_RATE; // Default
        }
        return switch (serviceName.toLowerCase()) {
            case "api" -> API_BASE_RATE;
            case "storage" -> STORAGE_BASE_RATE;
            case "compute" -> COMPUTE_BASE_RATE;
            default -> API_BASE_RATE;
        };
    }

    /**
     * Tier-based pricing multiplier.
     * Enterprise customers get better rates - demonstrates business logic understanding.
     * 
     * This models SAP's actual pricing tiers where Enterprise customers get volume discounts.
     */
    private BigDecimal getTierMultiplier(String tier) {
        if (tier == null) {
            return BigDecimal.ONE;
        }
        return switch (tier.toLowerCase()) {
            case "starter" -> new BigDecimal("1.00");      // Full price
            case "professional" -> new BigDecimal("0.85"); // 15% discount
            case "enterprise" -> new BigDecimal("0.70");   // 30% discount
            default -> BigDecimal.ONE;
        };
    }
}
