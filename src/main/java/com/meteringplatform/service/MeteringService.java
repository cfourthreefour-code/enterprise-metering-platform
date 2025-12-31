package com.meteringplatform.service;

import com.meteringplatform.exception.QuotaExceededException;
import com.meteringplatform.model.UsageEvent;
import com.meteringplatform.model.dto.MeterRequest;
import com.meteringplatform.model.dto.QuotaStatus;
import com.meteringplatform.model.dto.UsageResponse;
import com.meteringplatform.repository.UsageEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class MeteringService {

    private final UsageEventRepository usageRepository;
    private final BillingService billingService;
    private final QuotaService quotaService;

    public MeteringService(UsageEventRepository usageRepository,
                          BillingService billingService,
                          QuotaService quotaService) {
        this.usageRepository = usageRepository;
        this.billingService = billingService;
        this.quotaService = quotaService;
    }


    @Transactional
    public UsageResponse recordUsage(MeterRequest request) {
        // check quota before recording
        QuotaStatus quotaStatus = quotaService.checkQuota(
            request.getTenantId(),
            request.getServiceName(),
            request.getUnitsConsumed()
        );

        if("exceeded".equals(quotaStatus.getStatus())) {
            throw new QuotaExceededException(
                "Quota exceeded for tenant: " + request.getTenantId() +
                ". " + quotaStatus.getMessage()
            );
        }

        BigDecimal unitPrice = billingService.getUnitPrice(
            request.getTenantId(),
            request.getServiceName()
        );

        BigDecimal totalCost = billingService.calculateCost(
            request.getTenantId(),
            request.getServiceName(),
            request.getUnitsConsumed()
        );

        UsageEvent event = new UsageEvent(
            request.getTenantId(),
            request.getServiceName(),
            request.getUnitsConsumed(),
            unitPrice,
            request.getOperation()
        );
        event.setUserId(request.getUserId());
        event.setCostEur(totalCost);

        UsageEvent savedEvent = usageRepository.save(event);

        // pass through quota warning if triggered
        String responseStatus = "warning".equals(quotaStatus.getStatus())
            ? "quota_warning"
            : "success";

        String message = "warning" .equals(quotaStatus.getStatus())
            ? quotaStatus.getMessage()
            : "Usage recorded successfully";
        return new UsageResponse(
            savedEvent.getEventId(),
            savedEvent.getTenantId(),
            savedEvent.getUnitsConsumed(),
            savedEvent.getCostEur(),
            responseStatus,
            message
        );
    }
}
