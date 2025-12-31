package com.meteringplatform1.meteringplatform.controller;

import com.meteringplatform1.meteringplatform.dto.request.CreateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.response.TenantListResponse;
import com.meteringplatform1.meteringplatform.dto.response.TenantResponse;
import com.meteringplatform1.meteringplatform.service.TenantService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for tenant management
 * Provides CRUD operations for tenants
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants", description = "Tenant management operations")
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @Operation(summary = "Create a new tenant", description = "Creates a new tenant with the provided information")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tenant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Tenant already exists")
    })
    public ResponseEntity<TenantResponse> createTenant(@Valid @RequestBody CreateTenantRequest request) {
        log.info("Creating tenant: {}", request.tenantId());
        TenantResponse response = tenantService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tenantId}")
    @Operation(summary = "Get tenant by ID", description = "Retrieves a tenant by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tenant found"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<TenantResponse> getTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId) {
        log.debug("Fetching tenant: {}", tenantId);
        TenantResponse response = tenantService.getTenantById(tenantId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{tenantId}")
    @Operation(summary = "Update tenant", description = "Updates an existing tenant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tenant updated successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<TenantResponse> updateTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId,
            @Valid @RequestBody UpdateTenantRequest request) {
        log.info("Updating tenant: {}", tenantId);
        TenantResponse response = tenantService.updateTenant(tenantId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{tenantId}")
    @Operation(summary = "Delete tenant", description = "Deletes a tenant by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tenant deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<Void> deleteTenant(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable String tenantId) {
        log.info("Deleting tenant: {}", tenantId);
        tenantService.deleteTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List all tenants", description = "Retrieves a paginated list of all tenants")
    @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    public ResponseEntity<TenantListResponse> getAllTenants(
            @PageableDefault(size = 20, sort = "tenantId") Pageable pageable) {
        log.debug("Fetching all tenants with pagination");
        TenantListResponse response = tenantService.getAllTenants(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get tenants by status", description = "Retrieves all tenants with a specific status")
    @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    public ResponseEntity<List<TenantResponse>> getTenantsByStatus(
            @Parameter(description = "Tenant status (active, suspended, trial)", required = true)
            @PathVariable String status) {
        log.debug("Fetching tenants by status: {}", status);
        List<TenantResponse> response = tenantService.getTenantsByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tier/{tier}")
    @Operation(summary = "Get tenants by tier", description = "Retrieves all tenants with a specific tier")
    @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    public ResponseEntity<List<TenantResponse>> getTenantsByTier(
            @Parameter(description = "Tenant tier (starter, professional, enterprise)", required = true)
            @PathVariable String tier) {
        log.debug("Fetching tenants by tier: {}", tier);
        List<TenantResponse> response = tenantService.getTenantsByTier(tier);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search tenants by name", description = "Searches tenants by name (case-insensitive partial match)")
    @ApiResponse(responseCode = "200", description = "Search completed successfully")
    public ResponseEntity<List<TenantResponse>> searchTenants(
            @Parameter(description = "Search term for tenant name", required = true)
            @RequestParam String name) {
        log.debug("Searching tenants by name: {}", name);
        List<TenantResponse> response = tenantService.searchTenantsByName(name);
        return ResponseEntity.ok(response);
    }
}
