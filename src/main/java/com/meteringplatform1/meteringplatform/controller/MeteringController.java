package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.request.CreateUsageEventRequest;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventListResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageEventResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageRecordedResponse;
import com.meteringplatform1.meteringplatform.service.MeteringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * REST Controller for usage metering
 * Provides endpoints for recording and retrieving usage events
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/meter")
@RequiredArgsConstructor
@Tag(name = "Metering", description = "Usage metering and tracking operations")
public class MeteringController {

    private final MeteringService meteringService;

    @PostMapping
    @Operation(
            summary = "Record usage event",
            description = "Records a usage consumption event. Checks quota limits before recording."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usage recorded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Quota exceeded"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<UsageRecordedResponse> recordUsage(@Valid @RequestBody CreateUsageEventRequest request) {
        log.info("Recording usage for tenant: {}, service: {}, units: {}",
                request.tenantId(), request.serviceName(), request.unitsConsumed());
        
        UsageRecordedResponse response = meteringService.recordUsage(request);
        return ResponseEntity.ok(response);
    }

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
        
        log.debug("Fetching usage history for tenant: {} from {} to {}", tenantId, start, end);
        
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

    @GetMapping("/usage/{tenantId}/paginated")
    @Operation(
            summary = "Get usage history (paginated)",
            description = "Retrieves a paginated list of usage events for a tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usage history retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<UsageEventListResponse> getUsageHistoryPaginated(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @PageableDefault(size = 20, sort = "eventTimestamp") Pageable pageable) {
        
        log.debug("Fetching paginated usage history for tenant: {}", tenantId);
        UsageEventListResponse response = meteringService.getUsageEvents(tenantId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/usage/{tenantId}/service/{serviceName}")
    @Operation(
            summary = "Get usage events by service",
            description = "Retrieves all usage events for a tenant and specific service"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usage events retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<UsageEventResponse>> getUsageEventsByService(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName) {
        
        log.debug("Fetching usage events for tenant: {}, service: {}", tenantId, serviceName);
        List<UsageEventResponse> response = meteringService.getUsageEventsByService(tenantId, serviceName);
        return ResponseEntity.ok(response);
    }
}
