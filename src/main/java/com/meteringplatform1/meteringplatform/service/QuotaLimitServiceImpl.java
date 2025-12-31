package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.mapper.EntityMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.response.QuotaLimitResponse;
import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.exception.ValidationException;
import com.meteringplatform1.meteringplatform.repository.QuotaLimitRepository;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation for quota limit management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuotaLimitServiceImpl implements QuotaLimitService {

    private final QuotaLimitRepository quotaLimitRepository;
    private final TenantRepository tenantRepository;

    @Override
    @Transactional
    public QuotaLimitResponse createQuotaLimit(CreateQuotaLimitRequest request) {
        log.info("Creating quota limit for tenant: {}, service: {}", request.tenantId(), request.serviceName());

        // Validate tenant exists
        Tenant tenant = tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", request.tenantId()));

        // Check if quota limit already exists
        if (quotaLimitRepository.existsByTenantIdAndServiceName(request.tenantId(), request.serviceName())) {
            throw new ValidationException(
                    String.format("Quota limit already exists for tenant '%s' and service '%s'",
                            request.tenantId(), request.serviceName())
            );
        }

        // Validate limits
        if (request.monthlyLimit() <= 0) {
            throw new ValidationException("Monthly limit must be positive");
        }
        if (request.dailyLimit() != null && request.dailyLimit() <= 0) {
            throw new ValidationException("Daily limit must be positive if provided");
        }
        if (request.warningThreshold() != null && request.warningThreshold() < 0) {
            throw new ValidationException("Warning threshold must be non-negative");
        }

        QuotaLimit quotaLimit = EntityMapper.toEntity(request, tenant);
        QuotaLimit saved = quotaLimitRepository.save(quotaLimit);

        log.info("Quota limit created successfully. ID: {}", saved.getLimitId());
        return EntityMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public QuotaLimitResponse getQuotaLimit(String tenantId, String serviceName) {
        log.debug("Fetching quota limit for tenant: {}, service: {}", tenantId, serviceName);

        QuotaLimit quotaLimit = quotaLimitRepository
                .findByTenantIdAndServiceName(tenantId, serviceName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "QuotaLimit",
                        String.format("tenantId=%s,serviceName=%s", tenantId, serviceName)
                ));

        return EntityMapper.toResponse(quotaLimit);
    }

    @Override
    @Transactional
    public QuotaLimitResponse updateQuotaLimit(String tenantId, String serviceName, UpdateQuotaLimitRequest request) {
        log.info("Updating quota limit for tenant: {}, service: {}", tenantId, serviceName);

        QuotaLimit quotaLimit = quotaLimitRepository
                .findByTenantIdAndServiceName(tenantId, serviceName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "QuotaLimit",
                        String.format("tenantId=%s,serviceName=%s", tenantId, serviceName)
                ));

        // Validate updates
        if (request.monthlyLimit() != null && request.monthlyLimit() <= 0) {
            throw new ValidationException("Monthly limit must be positive");
        }
        if (request.dailyLimit() != null && request.dailyLimit() <= 0) {
            throw new ValidationException("Daily limit must be positive if provided");
        }
        if (request.warningThreshold() != null && request.warningThreshold() < 0) {
            throw new ValidationException("Warning threshold must be non-negative");
        }

        EntityMapper.updateEntity(request, quotaLimit);
        QuotaLimit updated = quotaLimitRepository.save(quotaLimit);

        log.info("Quota limit updated successfully");
        return EntityMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteQuotaLimit(String tenantId, String serviceName) {
        log.info("Deleting quota limit for tenant: {}, service: {}", tenantId, serviceName);

        QuotaLimit quotaLimit = quotaLimitRepository
                .findByTenantIdAndServiceName(tenantId, serviceName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "QuotaLimit",
                        String.format("tenantId=%s,serviceName=%s", tenantId, serviceName)
                ));

        quotaLimitRepository.delete(quotaLimit);
        log.info("Quota limit deleted successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuotaLimitResponse> getQuotaLimitsByTenant(String tenantId) {
        log.debug("Fetching all quota limits for tenant: {}", tenantId);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        return EntityMapper.toQuotaLimitResponseList(
                quotaLimitRepository.findByTenant_TenantId(tenantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuotaLimitResponse> getActiveQuotaLimitsByTenant(String tenantId) {
        log.debug("Fetching active quota limits for tenant: {}", tenantId);

        // Validate tenant exists
        if (!tenantRepository.existsByTenantId(tenantId)) {
            throw new ResourceNotFoundException("Tenant", tenantId);
        }

        return EntityMapper.toQuotaLimitResponseList(
                quotaLimitRepository.findActiveByTenantId(tenantId)
        );
    }
}
