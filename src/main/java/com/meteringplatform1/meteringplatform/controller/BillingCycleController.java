package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.request.CreateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateBillingCycleRequest;
import com.meteringplatform1.meteringplatform.dto.response.BillingCycleResponse;
import com.meteringplatform1.meteringplatform.service.BillingCycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for billing cycle management
 * Provides CRUD operations for billing cycles and invoice generation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/billing-cycles")
@RequiredArgsConstructor
@Tag(name = "Billing Cycles", description = "Billing cycle and invoice management operations")
public class BillingCycleController {

    private final BillingCycleService billingCycleService;

    @PostMapping
    @Operation(
            summary = "Create a new billing cycle",
            description = "Creates a new billing cycle for a tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Billing cycle created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Tenant not found"),
            @ApiResponse(responseCode = "409", description = "Billing cycle already exists for this period")
    })
    public ResponseEntity<BillingCycleResponse> createBillingCycle(@Valid @RequestBody CreateBillingCycleRequest request) {
        log.info("Creating billing cycle for tenant: {}, period: {} to {}",
                request.tenantId(), request.periodStart(), request.periodEnd());
        BillingCycleResponse response = billingCycleService.createBillingCycle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{cycleId}")
    @Operation(
            summary = "Get billing cycle by ID",
            description = "Retrieves a billing cycle by its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Billing cycle found"),
            @ApiResponse(responseCode = "404", description = "Billing cycle not found")
    })
    public ResponseEntity<BillingCycleResponse> getBillingCycle(
            @Parameter(description = "Billing cycle ID", required = true)
            @PathVariable UUID cycleId) {
        log.debug("Fetching billing cycle: {}", cycleId);
        BillingCycleResponse response = billingCycleService.getBillingCycleById(cycleId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cycleId}")
    @Operation(
            summary = "Update billing cycle",
            description = "Updates an existing billing cycle"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Billing cycle updated successfully"),
            @ApiResponse(responseCode = "404", description = "Billing cycle not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<BillingCycleResponse> updateBillingCycle(
            @Parameter(description = "Billing cycle ID", required = true)
            @PathVariable UUID cycleId,
            @Valid @RequestBody UpdateBillingCycleRequest request) {
        log.info("Updating billing cycle: {}", cycleId);
        BillingCycleResponse response = billingCycleService.updateBillingCycle(cycleId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{cycleId}")
    @Operation(
            summary = "Delete billing cycle",
            description = "Deletes a billing cycle by its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Billing cycle deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Billing cycle not found")
    })
    public ResponseEntity<Void> deleteBillingCycle(
            @Parameter(description = "Billing cycle ID", required = true)
            @PathVariable UUID cycleId) {
        log.info("Deleting billing cycle: {}", cycleId);
        billingCycleService.deleteBillingCycle(cycleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tenant/{tenantId}")
    @Operation(
            summary = "Get billing cycles for tenant",
            description = "Retrieves all billing cycles for a specific tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Billing cycles retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<BillingCycleResponse>> getBillingCyclesByTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId) {
        log.debug("Fetching billing cycles for tenant: {}", tenantId);
        List<BillingCycleResponse> response = billingCycleService.getBillingCyclesByTenant(tenantId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tenant/{tenantId}/period")
    @Operation(
            summary = "Get billing cycle by period",
            description = "Retrieves a billing cycle for a tenant within a specific period"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Billing cycle found"),
            @ApiResponse(responseCode = "404", description = "Billing cycle not found")
    })
    public ResponseEntity<BillingCycleResponse> getBillingCycleByPeriod(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Period start date (ISO date format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @Parameter(description = "Period end date (ISO date format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        log.debug("Fetching billing cycle for tenant: {}, period: {} to {}", tenantId, periodStart, periodEnd);
        BillingCycleResponse response = billingCycleService.getBillingCycleByPeriod(tenantId, periodStart, periodEnd);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate/{tenantId}")
    @Operation(
            summary = "Generate billing cycle from usage",
            description = "Generates a billing cycle by aggregating usage events for a tenant within a period"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Billing cycle generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Tenant not found"),
            @ApiResponse(responseCode = "409", description = "Billing cycle already exists for this period")
    })
    public ResponseEntity<BillingCycleResponse> generateBillingCycle(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Parameter(description = "Period start date (ISO date format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @Parameter(description = "Period end date (ISO date format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        log.info("Generating billing cycle for tenant: {}, period: {} to {}", tenantId, periodStart, periodEnd);
        BillingCycleResponse response = billingCycleService.generateBillingCycle(tenantId, periodStart, periodEnd);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
