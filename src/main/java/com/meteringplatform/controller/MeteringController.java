package com.meteringplatform.controller;

import com.meteringplatform.exception.QuotaExceededException;
import com.meteringplatform.model.UsageEvent;
import com.meteringplatform.model.dto.MeterRequest;
import com.meteringplatform.model.dto.UsageResponse;
import com.meteringplatform.repository.UsageEventRepository;
import com.meteringplatform.service.MeteringService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/meter")
public class MeteringController {

    private final MeteringService meteringService;
    private final UsageEventRepository usageRepository;

    public MeteringController(MeteringService meteringService,UsageEventRepository usageRepository) {
        this.meteringService = meteringService;
        this.usageRepository = usageRepository;
    }

    @PostMapping
    public ResponseEntity<?> recordUsage(@Valid @RequestBody MeterRequest request) {
        try {
            UsageResponse response = meteringService.recordUsage(request);

            return ResponseEntity.ok(response);
        } catch (QuotaExceededException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now().toString());
            error.put("error", "quota_exceeded");
            error.put("message", ex.getMessage());
            error.put("status", 403);
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(error);
        } catch (Exception ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now().toString());
            error.put("error", "internal_error");
            error.put("message", "An unexpected error occurred");
            error.put("status", 500);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping( "/usage/{tenantId}" )
    public ResponseEntity<List<UsageEvent>> getUsageHistory(@PathVariable String tenantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam( required = false ) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {

        // default to last 30 days
        if (start == null) {
            start = LocalDateTime.now().minusDays(30);
        }

        if (end == null) {
            end = LocalDateTime.now();
        }

        List<UsageEvent> events = usageRepository
            .findByTenantIdAndEventTimestampBetween(tenantId, start, end);
        return ResponseEntity.ok(events);
    }
}
