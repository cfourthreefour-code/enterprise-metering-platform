package com.meteringplatform.service;

import com.meteringplatform.model.QuotaLimit;
import com.meteringplatform.model.dto.QuotaStatus;
import com.meteringplatform.repository.QuotaLimitRepository;
import com.meteringplatform.repository.UsageEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuotaService {

    private final QuotaLimitRepository quotaRepository;
    private final UsageEventRepository usageRepository;

    public QuotaService(QuotaLimitRepository quotaRepository,
                       UsageEventRepository usageRepository) {
        this.quotaRepository = quotaRepository;
        this.usageRepository = usageRepository;
    }

    public Map<String, Object> getQuotaStatusForTenant(String tenantId) {
        List<QuotaLimit> quotaLimits = quotaRepository.findByTenantId(tenantId);
        
        LocalDateTime monthStart = LocalDateTime.now()
            .withDayOfMonth(1)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0);
        
        Map<String, Object> result = new HashMap<>();
        result.put("tenantId", tenantId);
        
        List<Map<String, Object>> serviceQuotas = new ArrayList<>();
        int totalLimit = 0;
        int totalUsed = 0;
        
        for (QuotaLimit quota : quotaLimits) {
            if(!Boolean.TRUE.equals(quota.getIsActive())) {
                continue;
            }
            
            Integer currentUsage = usageRepository.sumUnitsByTenantAndServiceSince(
                tenantId, quota.getServiceName(), monthStart
            );
            if (currentUsage == null) {
                currentUsage = 0;
            }
            
            int remaining = quota.getMonthlyLimit() - currentUsage;
            double percentageUsed = quota.getMonthlyLimit() > 0 
                ? (currentUsage * 100.0 / quota.getMonthlyLimit()) 
                : 0;
            
            String status;
            if(currentUsage > quota.getMonthlyLimit()) {
                status = "exceeded";
            } else if (quota.getWarningThreshold() != null && currentUsage >= quota.getWarningThreshold()) {
                status = "warning";
            } else {
                status = "ok";
            }
            
            Map<String, Object> serviceQuota = new HashMap<>();
            serviceQuota.put("serviceName", quota.getServiceName());
            serviceQuota.put("monthlyLimit", quota.getMonthlyLimit());
            serviceQuota.put("currentUsage", currentUsage);
            serviceQuota.put("remaining", Math.max(0, remaining));
            serviceQuota.put("percentageUsed", Math.round(percentageUsed * 100.0) / 100.0);
            serviceQuota.put("status", status);
            serviceQuota.put("warningThreshold", quota.getWarningThreshold());
            
            serviceQuotas.add(serviceQuota);
            
            totalLimit += quota.getMonthlyLimit();
            totalUsed += currentUsage;
        }
        
        result.put("services", serviceQuotas);
        result.put("summary", Map.of(
            "totalLimit", totalLimit,
            "totalUsed", totalUsed,
            "totalRemaining", Math.max(0, totalLimit - totalUsed),
            "overallPercentageUsed", totalLimit > 0 ? Math.round((totalUsed * 100.0 / totalLimit) * 100.0) / 100.0 : 0
        ));
        return result;
    }


    public QuotaStatus checkQuota(String tenantId, String serviceName, Integer newUnits) {
        if (newUnits == null) {
            newUnits = 0;
        }

        QuotaLimit quota = quotaRepository
            .findByTenantIdAndServiceName(tenantId, serviceName)
            .orElse(null);

        // no quota means unlimited
        if (quota == null || !Boolean.TRUE.equals(quota.getIsActive())) {
            return new QuotaStatus("ok", "No quota configured", 0, 0);
        }

        // usage resets monthly
        LocalDateTime monthStart = LocalDateTime.now()
            .withDayOfMonth(1) .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0);

        Integer currentUsage = usageRepository.sumUnitsByTenantAndServiceSince(
            tenantId, serviceName, monthStart
        );

        // sum returns null when no rows
        if(currentUsage == null) {
            currentUsage = 0;
        }

        Integer projectedUsage = currentUsage + newUnits;

        if (projectedUsage > quota.getMonthlyLimit()) {
            return new QuotaStatus(
                "exceeded",
                String.format("Monthly quota exceeded. Limit: %d, Projected: %d",
                    quota.getMonthlyLimit(), projectedUsage),
                projectedUsage,
                quota.getMonthlyLimit()
            );
        }

        if(quota.getWarningThreshold() != null &&
            projectedUsage >= quota.getWarningThreshold()) {
            return new QuotaStatus(
                "warning",
                String.format("Approaching quota limit (%.0f%% used)",
                    (projectedUsage * 100.0 / quota.getMonthlyLimit())),
                projectedUsage,
                quota.getMonthlyLimit()
            );
        }

        return new QuotaStatus("ok", "Within quota", projectedUsage, quota.getMonthlyLimit());
    }
}
