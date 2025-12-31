package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.mapper.EntityMapper;
import com.meteringplatform1.meteringplatform.dto.response.InvoiceResponse;
import com.meteringplatform1.meteringplatform.dto.response.SystemMetricsResponse;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * Service implementation for analytics and reporting
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UsageEventRepository usageEventRepository;
    private final TenantRepository tenantRepository;

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse generateInvoice(String tenantId, LocalDate start, LocalDate end) {
        log.info("Generating invoice for tenant: {}, period: {} to {}", tenantId, start, end);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        // Use repository method to generate invoice
        com.meteringplatform.model.dto.InvoiceDTO invoiceDTO = usageEventRepository.generateInvoice(tenantId, start, end);

        if (invoiceDTO == null) {
            throw new ResourceNotFoundException("Invoice", String.format("tenantId=%s,period=%s to %s", tenantId, start, end));
        }

        return EntityMapper.toInvoiceResponse(invoiceDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> generateAllInvoices(LocalDate start, LocalDate end) {
        log.info("Generating invoices for all active tenants, period: {} to {}", start, end);

        List<com.meteringplatform.model.dto.InvoiceDTO> invoiceDTOs = usageEventRepository.generateAllInvoices(start, end);

        return EntityMapper.toInvoiceResponseList(invoiceDTOs);
    }

    @Override
    @Transactional(readOnly = true)
    public SystemMetricsResponse getSystemMetrics() {
        log.debug("Fetching system-wide metrics");

        Long totalEvents = usageEventRepository.count();
        Long totalUnits = usageEventRepository.sumTotalUnits();
        BigDecimal totalRevenue = usageEventRepository.sumTotalCost();
        Long activeTenants = usageEventRepository.countDistinctTenants();

        if (totalUnits == null) {
            totalUnits = 0L;
        }
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }
        if (activeTenants == null) {
            activeTenants = 0L;
        }

        return new SystemMetricsResponse(
                totalEvents,
                totalUnits,
                totalRevenue,
                activeTenants
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getUsageBreakdownByService(String tenantId, LocalDate start, LocalDate end) {
        log.debug("Fetching usage breakdown for tenant: {}, period: {} to {}", tenantId, start, end);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        // Convert dates to Instant for query
        java.time.Instant startInstant = start.atStartOfDay(ZoneId.systemDefault()).toInstant();
        java.time.Instant endInstant = end.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant();

        return usageEventRepository.getUsageBreakdownByService(tenantId, startInstant, endInstant);
    }
}
