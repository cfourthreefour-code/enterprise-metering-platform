package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.request.CreateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.response.QuotaLimitResponse;
import com.meteringplatform1.meteringplatform.service.QuotaLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for quota limit management
 * Provides CRUD operations for quota limits
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/quota-limits")
@RequiredArgsConstructor
@Tag(name = "Quota Limits", description = "Quota limit management operations")
public class QuotaLimitController {

    private final QuotaLimitService quotaLimitService;

    @PostMapping
    @Operation(
            summary = "Create a new quota limit",
            description = "Creates a new quota limit for a tenant and service"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Quota limit created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Tenant not found"),
            @ApiResponse(responseCode = "409", description = "Quota limit already exists")
    })
    public ResponseEntity<QuotaLimitResponse> createQuotaLimit(@Valid @RequestBody CreateQuotaLimitRequest request) {
        log.info("Creating quota limit for tenant: {}, service: {}", request.tenantId(), request.serviceName());
        QuotaLimitResponse response = quotaLimitService.createQuotaLimit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tenantId}/{serviceName}")
    @Operation(
            summary = "Get quota limit",
            description = "Retrieves a quota limit by tenant ID and service name"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quota limit found"),
            @ApiResponse(responseCode = "404", description = "Quota limit not found")
    })
    public ResponseEntity<QuotaLimitResponse> getQuotaLimit(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName) {
        log.debug("Fetching quota limit for tenant: {}, service: {}", tenantId, serviceName);
        QuotaLimitResponse response = quotaLimitService.getQuotaLimit(tenantId, serviceName);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{tenantId}/{serviceName}")
    @Operation(
            summary = "Update quota limit",
            description = "Updates an existing quota limit"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quota limit updated successfully"),
            @ApiResponse(responseCode = "404", description = "Quota limit not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<QuotaLimitResponse> updateQuotaLimit(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName,
            @Valid @RequestBody UpdateQuotaLimitRequest request) {
        log.info("Updating quota limit for tenant: {}, service: {}", tenantId, serviceName);
        QuotaLimitResponse response = quotaLimitService.updateQuotaLimit(tenantId, serviceName, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{tenantId}/{serviceName}")
    @Operation(
            summary = "Delete quota limit",
            description = "Deletes a quota limit by tenant ID and service name"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Quota limit deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Quota limit not found")
    })
    public ResponseEntity<Void> deleteQuotaLimit(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName) {
        log.info("Deleting quota limit for tenant: {}, service: {}", tenantId, serviceName);
        quotaLimitService.deleteQuotaLimit(tenantId, serviceName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tenant/{tenantId}")
    @Operation(
            summary = "Get all quota limits for tenant",
            description = "Retrieves all quota limits for a specific tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quota limits retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<QuotaLimitResponse>> getQuotaLimitsByTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId) {
        log.debug("Fetching quota limits for tenant: {}", tenantId);
        List<QuotaLimitResponse> response = quotaLimitService.getQuotaLimitsByTenant(tenantId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tenant/{tenantId}/active")
    @Operation(
            summary = "Get active quota limits for tenant",
            description = "Retrieves all active quota limits for a specific tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active quota limits retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<QuotaLimitResponse>> getActiveQuotaLimitsByTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId) {
        log.debug("Fetching active quota limits for tenant: {}", tenantId);
        List<QuotaLimitResponse> response = quotaLimitService.getActiveQuotaLimitsByTenant(tenantId);
        return ResponseEntity.ok(response);
    }
}
