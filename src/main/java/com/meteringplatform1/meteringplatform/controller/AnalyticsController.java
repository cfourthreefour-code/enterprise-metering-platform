package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.response.InvoiceResponse;
import com.meteringplatform1.meteringplatform.dto.response.SystemMetricsResponse;
import com.meteringplatform1.meteringplatform.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for analytics and reporting
 * Provides endpoints for invoice generation, metrics, and usage breakdowns
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Analytics, reporting, and invoice generation")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/invoice/{tenantId}")
    @Operation(
            summary = "Generate invoice for tenant",
            description = "Generates an invoice for a tenant within a specified date range"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Invoice generated successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<InvoiceResponse> getInvoice(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Period start date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @Parameter(description = "Period end date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        
        log.info("Generating invoice for tenant: {}, period: {} to {}", tenantId, start, end);
        
        // Default to current month
        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }
        if (end == null) {
            end = LocalDate.now();
        }
        
        InvoiceResponse invoice = analyticsService.generateInvoice(tenantId, start, end);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices")
    @Operation(
            summary = "Generate invoices for all tenants",
            description = "Generates invoices for all active tenants within a specified date range"
    )
    @ApiResponse(responseCode = "200", description = "Invoices generated successfully")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices(
            @Parameter(description = "Period start date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @Parameter(description = "Period end date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        
        log.info("Generating invoices for all tenants, period: {} to {}", start, end);
        
        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }
        if (end == null) {
            end = LocalDate.now();
        }
        
        List<InvoiceResponse> invoices = analyticsService.generateAllInvoices(start, end);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/metrics")
    @Operation(
            summary = "Get system-wide metrics",
            description = "Retrieves aggregated system-wide metrics including total events, units, revenue, and active tenants"
    )
    @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully")
    public ResponseEntity<SystemMetricsResponse> getSystemMetrics() {
        log.debug("Fetching system-wide metrics");
        SystemMetricsResponse metrics = analyticsService.getSystemMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/breakdown/{tenantId}")
    @Operation(
            summary = "Get usage breakdown by service",
            description = "Retrieves usage breakdown by service for a tenant within a specified date range"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Breakdown retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<Map<String, Object>>> getUsageBreakdown(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Period start date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @Parameter(description = "Period end date (ISO date format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        
        log.debug("Fetching usage breakdown for tenant: {}, period: {} to {}", tenantId, start, end);
        
        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }
        if (end == null) {
            end = LocalDate.now();
        }
        
        List<Map<String, Object>> breakdown = analyticsService.getUsageBreakdownByService(tenantId, start, end);
        return ResponseEntity.ok(breakdown);
    }
}
