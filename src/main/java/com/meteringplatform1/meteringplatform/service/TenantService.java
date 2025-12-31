package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.response.TenantListResponse;
import com.meteringplatform1.meteringplatform.dto.response.TenantResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for tenant management operations
 */
public interface TenantService {

    /**
     * Create a new tenant
     */
    TenantResponse createTenant(CreateTenantRequest request);

    /**
     * Get tenant by ID
     */
    TenantResponse getTenantById(String tenantId);

    /**
     * Update an existing tenant
     */
    TenantResponse updateTenant(String tenantId, UpdateTenantRequest request);

    /**
     * Delete a tenant
     */
    void deleteTenant(String tenantId);

    /**
     * Get all tenants with pagination
     */
    TenantListResponse getAllTenants(Pageable pageable);

    /**
     * Get tenants by status
     */
    List<TenantResponse> getTenantsByStatus(String status);

    /**
     * Get tenants by tier
     */
    List<TenantResponse> getTenantsByTier(String tier);

    /**
     * Search tenants by name
     */
    List<TenantResponse> searchTenantsByName(String name);

    /**
     * Check if tenant exists
     */
    boolean tenantExists(String tenantId);
}
