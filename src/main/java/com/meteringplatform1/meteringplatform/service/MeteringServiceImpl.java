package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.mapper.EntityMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateUsageEventRequest;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventListResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventResponse;
import com.meteringplatform1.meteringplatform.dto.response.QuotaStatusResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageRecordedResponse;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.entity.UsageEvent;
import com.meteringplatform1.meteringplatform.exception.QuotaExceededException;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Metering Service - Main orchestration layer
 * 
 * This service coordinates the entire metering workflow.
 * Demonstrates service layer pattern with clear separation of concerns.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MeteringServiceImpl implements MeteringService {

    private final UsageEventRepository usageEventRepository;
    private final TenantRepository tenantRepository;
    private final BillingService billingService;
    private final QuotaService quotaService;

    @Override
    @Transactional
    public UsageRecordedResponse recordUsage(CreateUsageEventRequest request) {
        log.info("Recording usage for tenant: {}, service: {}, units: {}",
                request.tenantId(), request.serviceName(), request.unitsConsumed());

        // 1. Validate tenant exists
        Tenant tenant = tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", request.tenantId()));

        // 2. Check quota limits BEFORE recording
        QuotaStatusResponse quotaStatus = quotaService.checkQuota(
                request.tenantId(),
                request.serviceName(),
                request.unitsConsumed()
        );

        if ("exceeded".equals(quotaStatus.status())) {
            log.warn("Quota exceeded for tenant: {}, service: {}", request.tenantId(), request.serviceName());
            throw new QuotaExceededException(
                    request.tenantId(),
                    request.serviceName(),
                    quotaStatus.limit(),
                    quotaStatus.currentUsage()
            );
        }

        // 3. Calculate cost using tiered pricing
        BigDecimal unitPrice = billingService.getUnitPrice(
                request.tenantId(),
                request.serviceName()
        );

        BigDecimal totalCost = billingService.calculateCost(
                request.tenantId(),
                request.serviceName(),
                request.unitsConsumed()
        );

        // 4. Create and save usage event
        UsageEvent event = EntityMapper.toEntity(request, tenant);
        event.setUnitPrice(unitPrice);
        event.setCostEur(totalCost);

        UsageEvent savedEvent = usageEventRepository.save(event);

        // 5. Return response with quota warning if applicable
        String responseStatus = "warning".equals(quotaStatus.status())
                ? "quota_warning"
                : "success";

        String message = "warning".equals(quotaStatus.status())
                ? quotaStatus.message()
                : "Usage recorded successfully";

        log.info("Usage recorded successfully. Event ID: {}", savedEvent.getEventId());
        return EntityMapper.toRecordedResponse(savedEvent, responseStatus, message);
    }

    @Override
    @Transactional(readOnly = true)
    public UsageEventListResponse getUsageEvents(String tenantId, Pageable pageable) {
        log.debug("Fetching usage events for tenant: {}", tenantId);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        Page<UsageEvent> page = usageEventRepository.findByTenant_TenantId(tenantId, pageable);
        return EntityMapper.toUsageEventListResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageEventResponse> getUsageEventsByDateRange(String tenantId, Instant start, Instant end) {
        log.debug("Fetching usage events for tenant: {} between {} and {}", tenantId, start, end);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        List<UsageEvent> events = usageEventRepository.findByTenantIdAndEventTimestampBetween(
                tenantId, start, end
        );

        return EntityMapper.toUsageEventResponseList(events);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageEventResponse> getUsageEventsByService(String tenantId, String serviceName) {
        log.debug("Fetching usage events for tenant: {}, service: {}", tenantId, serviceName);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        List<UsageEvent> events = usageEventRepository.findByTenant_TenantIdAndServiceName(
                tenantId, serviceName
        );

        return EntityMapper.toUsageEventResponseList(events);
    }
}
