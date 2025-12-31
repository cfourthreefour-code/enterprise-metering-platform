package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.response.UsageEventResponse;
import com.meteringplatform1.meteringplatform.service.MeteringService;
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

import java.time.Instant;
import java.util.List;

/**
 * Alias controller for /api/usage endpoints
 * Provides backward compatibility and shorter endpoint paths
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Usage", description = "Usage history endpoints (alias)")
public class UsageController {

    private final MeteringService meteringService;

    @GetMapping("/usage/{tenantId}")
    @Operation(
            summary = "Get usage history",
            description = "Retrieves usage events for a tenant within a date range"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usage history retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<UsageEventResponse>> getUsageHistory(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Start date (ISO 8601 format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @Parameter(description = "End date (ISO 8601 format)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        
        log.debug("Fetching usage history for tenant: {} from {} to {} (via /api/usage endpoint)", tenantId, start, end);
        
        // Default: last 30 days
        if (start == null) {
            start = Instant.now().minusSeconds(30 * 24 * 60 * 60);
        }
        if (end == null) {
            end = Instant.now();
        }
        
        List<UsageEventResponse> response = meteringService.getUsageEventsByDateRange(tenantId, start, end);
        return ResponseEntity.ok(response);
    }
}
