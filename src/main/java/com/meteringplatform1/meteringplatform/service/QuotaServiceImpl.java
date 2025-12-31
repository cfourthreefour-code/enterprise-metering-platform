package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.response.QuotaStatusResponse;
import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.repository.QuotaLimitRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;

/**
 * Quota Service - Rate limiting enforcement
 * 
 * Demonstrates production-grade quota management
 * similar to SAP BTP service entitlements.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuotaServiceImpl implements QuotaService {

    private final QuotaLimitRepository quotaLimitRepository;
    private final UsageEventRepository usageEventRepository;

    @Override
    @Transactional(readOnly = true)
    public QuotaStatusResponse checkQuota(String tenantId, String serviceName, Integer newUnits) {
        log.debug("Checking quota for tenant: {}, service: {}, new units: {}", tenantId, serviceName, newUnits);

        if (newUnits == null) {
            newUnits = 0;
        }

        // 1. Get quota configuration
        QuotaLimit quota = quotaLimitRepository
                .findByTenantIdAndServiceName(tenantId, serviceName)
                .orElse(null);

        // No quota configured or inactive = unlimited
        if (quota == null || !Boolean.TRUE.equals(quota.getIsActive())) {
            log.debug("No active quota configured for tenant: {}, service: {}", tenantId, serviceName);
            return new QuotaStatusResponse("ok", "No quota configured", 0, 0, 0.0);
        }

        // 2. Calculate current month usage (start of month at 00:00:00)
        Instant monthStart = Instant.now()
                .atZone(ZoneId.systemDefault())
                .withDayOfMonth(1)
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .toInstant();

        Integer currentUsage = usageEventRepository.sumUnitsByTenantAndServiceSince(
                tenantId, serviceName, monthStart
        );

        // Handle null from SUM query
        if (currentUsage == null) {
            currentUsage = 0;
        }

        Integer projectedUsage = currentUsage + newUnits;

        log.debug("Current usage: {}, Projected usage: {}, Limit: {}", 
                currentUsage, projectedUsage, quota.getMonthlyLimit());

        // 3. Check limits
        if (projectedUsage > quota.getMonthlyLimit()) {
            log.warn("Quota exceeded for tenant: {}, service: {}. Limit: {}, Projected: {}",
                    tenantId, serviceName, quota.getMonthlyLimit(), projectedUsage);
            
            return new QuotaStatusResponse(
                    "exceeded",
                    String.format("Monthly quota exceeded. Limit: %d, Projected: %d",
                            quota.getMonthlyLimit(), projectedUsage),
                    projectedUsage,
                    quota.getMonthlyLimit(),
                    null // Will be calculated in the record
            );
        }

        if (quota.getWarningThreshold() != null &&
                projectedUsage >= quota.getWarningThreshold()) {
            log.warn("Quota warning for tenant: {}, service: {}. Usage: {}%",
                    tenantId, serviceName, (projectedUsage * 100.0 / quota.getMonthlyLimit()));
            
            return new QuotaStatusResponse(
                    "warning",
                    String.format("Approaching quota limit (%.0f%% used)",
                            (projectedUsage * 100.0 / quota.getMonthlyLimit())),
                    projectedUsage,
                    quota.getMonthlyLimit(),
                    null // Will be calculated in the record
            );
        }

        return new QuotaStatusResponse("ok", "Within quota", projectedUsage, quota.getMonthlyLimit(), null);
    }
}
