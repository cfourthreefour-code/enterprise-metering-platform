package com.meteringplatform.controller;

import com.meteringplatform.model.dto.InvoiceDTO;
import com.meteringplatform.repository.UsageEventRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final UsageEventRepository usageRepository;

    public AnalyticsController(UsageEventRepository usageRepository) {
        this.usageRepository = usageRepository;
    }

    @GetMapping( "/invoice/{tenantId}" )
    public ResponseEntity<InvoiceDTO> getInvoice(
            @PathVariable String tenantId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        // default to current month
        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }
        if (end == null) {
            end = LocalDate.now();
        }

        InvoiceDTO invoice = usageRepository.generateInvoice(tenantId, start, end);
        if (invoice == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(invoice);
    }


    @GetMapping("/invoices")
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }
        if (end == null) {
            end = LocalDate.now();
        }

        List<InvoiceDTO> invoices = usageRepository.generateAllInvoices(start, end);

        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        metrics.put("totalEvents", usageRepository.count());
        metrics.put("totalUnits", usageRepository.sumTotalUnits());

        BigDecimal totalRevenue = usageRepository.sumTotalCost();
        metrics.put("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);

        metrics.put("activeTenants", usageRepository.countDistinctTenants());
        return ResponseEntity.ok(metrics);
    }


    @GetMapping( "/breakdown/{tenantId}" )
    public ResponseEntity<List<Map<String, Object>>> getUsageBreakdown(
            @PathVariable String tenantId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam( required = false )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        if (start == null) {
            start = LocalDate.now().withDayOfMonth(1);
        }

        if (end == null) {
            end = LocalDate.now();
        }

        List<Map<String, Object>> breakdown = usageRepository.getUsageBreakdownByService(
            tenantId, start.atStartOfDay(), end.atTime(23, 59, 59));

        return ResponseEntity.ok(breakdown);
    }
}
