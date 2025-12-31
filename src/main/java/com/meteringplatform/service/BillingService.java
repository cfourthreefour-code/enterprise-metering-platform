package com.meteringplatform.service;

import com.meteringplatform.exception.TenantNotFoundException;
import com.meteringplatform.model.Tenant;
import com.meteringplatform.repository.TenantRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class BillingService {

    private final TenantRepository tenantRepository;

    // base pricing per unit in EUR
    private static final BigDecimal API_BASE_RATE = new BigDecimal("0.001"); // per call
    private static final BigDecimal STORAGE_BASE_RATE = new BigDecimal("0.05"); // per gb
    private static final BigDecimal COMPUTE_BASE_RATE = new BigDecimal("0.10"); // per hour

    public BillingService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public BigDecimal calculateCost(String tenantId, String serviceName, Integer units) {
        if(units == null || units <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal baseRate = getBaseRate(serviceName);

        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> { return new TenantNotFoundException("Tenant not found: " + tenantId); });

        BigDecimal tierMultiplier = getTierMultiplier(tenant.getTier());
        return BigDecimal.valueOf(units)
            .multiply(baseRate)
            .multiply(tierMultiplier)
            .setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal getBaseRate(String serviceName) {
        if (serviceName == null) {
            return API_BASE_RATE;
        }
        return switch (serviceName.toLowerCase()) {
            case "api" -> API_BASE_RATE;
            case "storage" -> STORAGE_BASE_RATE;
            case "compute" -> COMPUTE_BASE_RATE;
            default -> API_BASE_RATE;
        };
    }


    private BigDecimal getTierMultiplier(String tier) {
        if(tier == null) {
            return BigDecimal.ONE;
        }
        return switch (tier.toLowerCase()) {
            case "starter" -> new BigDecimal("1.00"); // full price
            case "professional" -> new BigDecimal("0.85"); // 15% off
            case "enterprise" -> new BigDecimal("0.70"); // 30% off
            default -> BigDecimal.ONE;
        };
    }

    public BigDecimal getUnitPrice(String tenantId, String serviceName) {
        BigDecimal baseRate = getBaseRate(serviceName);

        Tenant tenant = tenantRepository.findById(tenantId)
            .orElse(new Tenant(tenantId, "Unknown", "starter"));

        BigDecimal tierMultiplier = getTierMultiplier(tenant.getTier());

        return baseRate .multiply(tierMultiplier)
            .setScale(6, RoundingMode.HALF_UP);
    }
}
