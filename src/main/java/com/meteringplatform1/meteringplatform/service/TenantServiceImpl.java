package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.mapper.EntityMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.response.TenantListResponse;
import com.meteringplatform1.meteringplatform.dto.response.TenantResponse;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.exception.ValidationException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation for tenant management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;

    @Override
    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request) {
        log.info("Creating tenant with ID: {}", request.tenantId());

        // Check if tenant already exists
        if (tenantRepository.existsByTenantId(request.tenantId())) {
            throw new ValidationException(
                    String.format("Tenant with ID '%s' already exists", request.tenantId())
            );
        }

        // Validate tier
        validateTier(request.tier());
        if (request.status() != null) {
            validateStatus(request.status());
        }

        Tenant tenant = EntityMapper.toEntity(request);
        Tenant saved = tenantRepository.save(tenant);

        log.info("Tenant created successfully: {}", saved.getTenantId());
        return EntityMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantResponse getTenantById(String tenantId) {
        log.debug("Fetching tenant: {}", tenantId);
        
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        
        return EntityMapper.toResponse(tenant);
    }

    @Override
    @Transactional
    public TenantResponse updateTenant(String tenantId, UpdateTenantRequest request) {
        log.info("Updating tenant: {}", tenantId);

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        // Validate if tier/status are being updated
        if (request.tier() != null) {
            validateTier(request.tier());
        }
        if (request.status() != null) {
            validateStatus(request.status());
        }

        EntityMapper.updateEntity(request, tenant);
        Tenant updated = tenantRepository.save(tenant);

        log.info("Tenant updated successfully: {}", tenantId);
        return EntityMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteTenant(String tenantId) {
        log.info("Deleting tenant: {}", tenantId);

        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        tenantRepository.deleteById(tenantId);
        log.info("Tenant deleted successfully: {}", tenantId);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantListResponse getAllTenants(Pageable pageable) {
        log.debug("Fetching all tenants with pagination");
        
        Page<Tenant> page = tenantRepository.findAll(pageable);
        return EntityMapper.toTenantListResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantResponse> getTenantsByStatus(String status) {
        log.debug("Fetching tenants by status: {}", status);
        validateStatus(status);
        
        return EntityMapper.toTenantResponseList(tenantRepository.findByStatus(status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantResponse> getTenantsByTier(String tier) {
        log.debug("Fetching tenants by tier: {}", tier);
        validateTier(tier);
        
        return EntityMapper.toTenantResponseList(tenantRepository.findByTier(tier));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantResponse> searchTenantsByName(String name) {
        log.debug("Searching tenants by name: {}", name);
        
        return EntityMapper.toTenantResponseList(tenantRepository.searchByTenantName(name));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tenantExists(String tenantId) {
        return tenantRepository.existsByTenantId(tenantId);
    }

    private void validateTier(String tier) {
        if (tier != null && !tier.matches("starter|professional|enterprise")) {
            throw new ValidationException(
                    String.format("Invalid tier: %s. Must be one of: starter, professional, enterprise", tier)
            );
        }
    }

    private void validateStatus(String status) {
        if (status != null && !status.matches("active|suspended|trial")) {
            throw new ValidationException(
                    String.format("Invalid status: %s. Must be one of: active, suspended, trial", status)
            );
        }
    }
}
