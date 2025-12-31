package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.mapper.EntityMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.response.BillingCycleResponse;
import com.meteringplatform1.meteringplatform.entity.BillingCycle;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.entity.UsageEvent;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.exception.ValidationException;
import com.meteringplatform1.meteringplatform.repository.BillingCycleRepository;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

/**
 * Service implementation for billing cycle management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillingCycleServiceImpl implements BillingCycleService {

    private final BillingCycleRepository billingCycleRepository;
    private final TenantRepository tenantRepository;
    private final UsageEventRepository usageEventRepository;

    @Override
    @Transactional
    public BillingCycleResponse createBillingCycle(CreateBillingCycleRequest request) {
        log.info("Creating billing cycle for tenant: {}, period: {} to {}",
                request.tenantId(), request.periodStart(), request.periodEnd());

        // Validate tenant exists
        Tenant tenant = tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", request.tenantId()));

        // Validate period
        if (request.periodStart().isAfter(request.periodEnd())) {
            throw new ValidationException("Period start date must be before or equal to period end date");
        }

        // Check if billing cycle already exists for this period
        if (billingCycleRepository.findByTenantIdAndPeriod(
                request.tenantId(), request.periodStart(), request.periodEnd()).isPresent()) {
            throw new ValidationException(
                    String.format("Billing cycle already exists for tenant '%s' and period %s to %s",
                            request.tenantId(), request.periodStart(), request.periodEnd())
            );
        }

        // Validate invoice status
        if (request.invoiceStatus() != null && !request.invoiceStatus().matches("draft|issued|paid|overdue")) {
            throw new ValidationException("Invalid invoice status. Must be one of: draft, issued, paid, overdue");
        }

        BillingCycle billingCycle = EntityMapper.toEntity(request, tenant);
        BillingCycle saved = billingCycleRepository.save(billingCycle);

        log.info("Billing cycle created successfully. ID: {}", saved.getCycleId());
        return EntityMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BillingCycleResponse getBillingCycleById(UUID cycleId) {
        log.debug("Fetching billing cycle: {}", cycleId);

        BillingCycle billingCycle = billingCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("BillingCycle", cycleId.toString()));

        return EntityMapper.toResponse(billingCycle);
    }

    @Override
    @Transactional
    public BillingCycleResponse updateBillingCycle(UUID cycleId, UpdateBillingCycleRequest request) {
        log.info("Updating billing cycle: {}", cycleId);

        BillingCycle billingCycle = billingCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("BillingCycle", cycleId.toString()));

        // Validate period if being updated
        if (request.periodStart() != null && request.periodEnd() != null) {
            if (request.periodStart().isAfter(request.periodEnd())) {
                throw new ValidationException("Period start date must be before or equal to period end date");
            }
        }

        // Validate invoice status if being updated
        if (request.invoiceStatus() != null && !request.invoiceStatus().matches("draft|issued|paid|overdue")) {
            throw new ValidationException("Invalid invoice status. Must be one of: draft, issued, paid, overdue");
        }

        EntityMapper.updateEntity(request, billingCycle);
        BillingCycle updated = billingCycleRepository.save(billingCycle);

        log.info("Billing cycle updated successfully");
        return EntityMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteBillingCycle(UUID cycleId) {
        log.info("Deleting billing cycle: {}", cycleId);

        if (!billingCycleRepository.existsById(cycleId)) {
            throw new ResourceNotFoundException("BillingCycle", cycleId.toString());
        }

        billingCycleRepository.deleteById(cycleId);
        log.info("Billing cycle deleted successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillingCycleResponse> getBillingCyclesByTenant(String tenantId) {
        log.debug("Fetching billing cycles for tenant: {}", tenantId);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        return EntityMapper.toBillingCycleResponseList(
                billingCycleRepository.findByTenant_TenantId(tenantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BillingCycleResponse getBillingCycleByPeriod(String tenantId, LocalDate periodStart, LocalDate periodEnd) {
        log.debug("Fetching billing cycle for tenant: {}, period: {} to {}", tenantId, periodStart, periodEnd);

        BillingCycle billingCycle = billingCycleRepository
                .findByTenantIdAndPeriod(tenantId, periodStart, periodEnd)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "BillingCycle",
                        String.format("tenantId=%s,period=%s to %s", tenantId, periodStart, periodEnd)
                ));

        return EntityMapper.toResponse(billingCycle);
    }

    @Override
    @Transactional
    public BillingCycleResponse generateBillingCycle(String tenantId, LocalDate periodStart, LocalDate periodEnd) {
        log.info("Generating billing cycle for tenant: {}, period: {} to {}", tenantId, periodStart, periodEnd);

        // Validate tenant exists
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        // Check if billing cycle already exists
        if (billingCycleRepository.findByTenantIdAndPeriod(tenantId, periodStart, periodEnd).isPresent()) {
            throw new ValidationException(
                    String.format("Billing cycle already exists for tenant '%s' and period %s to %s",
                            tenantId, periodStart, periodEnd)
            );
        }

        // Convert dates to Instant for query
        Instant startInstant = periodStart.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = periodEnd.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant();

        // Aggregate usage events for the period
        List<UsageEvent> events = usageEventRepository.findByTenantIdAndEventTimestampBetween(
                tenantId, startInstant, endInstant
        );

        // Calculate totals
        int totalUnits = events.stream()
                .mapToInt(e -> e.getUnitsConsumed() != null ? e.getUnitsConsumed() : 0)
                .sum();

        BigDecimal totalCost = events.stream()
                .map(e -> e.getCostEur() != null ? e.getCostEur() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int eventCount = events.size();

        // Create billing cycle
        BillingCycle billingCycle = new BillingCycle();
        billingCycle.setTenant(tenant);
        billingCycle.setPeriodStart(periodStart);
        billingCycle.setPeriodEnd(periodEnd);
        billingCycle.setTotalUnits(totalUnits);
        billingCycle.setTotalCostEur(totalCost);
        billingCycle.setEventCount(eventCount);
        billingCycle.setInvoiceStatus("draft");

        BillingCycle saved = billingCycleRepository.save(billingCycle);

        log.info("Billing cycle generated successfully. ID: {}, Total cost: {}", saved.getCycleId(), totalCost);
        return EntityMapper.toResponse(saved);
    }
}
