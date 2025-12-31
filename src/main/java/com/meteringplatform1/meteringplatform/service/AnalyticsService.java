package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.response.InvoiceResponse;
import com.meteringplatform1.meteringplatform.dto.response.SystemMetricsResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service interface for analytics and reporting
 */
public interface AnalyticsService {

    /**
     * Generate invoice for a tenant in a date range
     */
    InvoiceResponse generateInvoice(String tenantId, LocalDate start, LocalDate end);

    /**
     * Generate invoices for all active tenants in a date range
     */
    List<InvoiceResponse> generateAllInvoices(LocalDate start, LocalDate end);

    /**
     * Get system-wide metrics
     */
    SystemMetricsResponse getSystemMetrics();

    /**
     * Get usage breakdown by service for a tenant
     */
    List<Map<String, Object>> getUsageBreakdownByService(String tenantId, LocalDate start, LocalDate end);
}
