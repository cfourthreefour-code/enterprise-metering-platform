package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Quota Limit Repository - Data access for quota management
 * 
 * Provides queries for rate limiting configuration, including finding quotas
 * by tenant, service, and active status with pagination support.
 */
@Repository
public interface QuotaLimitRepository extends JpaRepository<QuotaLimit, UUID> {

    // ============================================================
    // Basic Query Methods
    // ============================================================

    /**
     * Find quota limit by tenant ID and service name
     * This is the primary lookup method for quota checking
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.serviceName = :serviceName")
    Optional<QuotaLimit> findByTenantIdAndServiceName(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName);

    /**
     * Find all quota limits for a tenant
     */
    List<QuotaLimit> findByTenant_TenantId(String tenantId);

    /**
     * Find all quota limits for a tenant with pagination
     */
    Page<QuotaLimit> findByTenant_TenantId(String tenantId, Pageable pageable);

    /**
     * Find all quota limits for a service across all tenants
     */
    List<QuotaLimit> findByServiceName(String serviceName);

    /**
     * Find all quota limits for a service with pagination
     */
    Page<QuotaLimit> findByServiceName(String serviceName, Pageable pageable);

    /**
     * Find quota limit by tenant and service (alternative method name)
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.serviceName = :serviceName")
    Optional<QuotaLimit> findByTenant_TenantIdAndServiceName(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName);

    // ============================================================
    // Active Status Queries
    // ============================================================

    /**
     * Find all active quota limits for a tenant
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.isActive = true")
    List<QuotaLimit> findActiveByTenantId(@Param("tenantId") String tenantId);

    /**
     * Find all active quota limits for a tenant with pagination
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.isActive = true")
    Page<QuotaLimit> findActiveByTenantId(@Param("tenantId") String tenantId, Pageable pageable);

    /**
     * Find all active quota limits
     */
    List<QuotaLimit> findByIsActiveTrue();

    /**
     * Find all active quota limits with pagination
     */
    Page<QuotaLimit> findByIsActiveTrue(Pageable pageable);

    /**
     * Find all inactive quota limits
     */
    List<QuotaLimit> findByIsActiveFalse();

    /**
     * Find all inactive quota limits with pagination
     */
    Page<QuotaLimit> findByIsActiveFalse(Pageable pageable);

    /**
     * Find active quota limit by tenant and service
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.serviceName = :serviceName " +
           "AND q.isActive = true")
    Optional<QuotaLimit> findActiveByTenantIdAndServiceName(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName);

    // ============================================================
    // Combined Filtering Queries
    // ============================================================

    /**
     * Find quota limits by tenant, service, and active status
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.serviceName = :serviceName " +
           "AND q.isActive = :isActive")
    Optional<QuotaLimit> findByTenantIdAndServiceNameAndIsActive(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName,
            @Param("isActive") Boolean isActive);

    /**
     * Find quota limits by tenant and active status
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.isActive = :isActive")
    List<QuotaLimit> findByTenantIdAndIsActive(
            @Param("tenantId") String tenantId,
            @Param("isActive") Boolean isActive);

    /**
     * Find quota limits by tenant and active status with pagination
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.isActive = :isActive")
    Page<QuotaLimit> findByTenantIdAndIsActive(
            @Param("tenantId") String tenantId,
            @Param("isActive") Boolean isActive,
            Pageable pageable);

    // ============================================================
    // Count and Existence Queries
    // ============================================================

    /**
     * Check if quota limit exists for tenant and service
     */
    @Query("SELECT COUNT(q) > 0 FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.serviceName = :serviceName")
    boolean existsByTenantIdAndServiceName(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName);

    /**
     * Count quota limits for a tenant
     */
    @Query("SELECT COUNT(q) FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId")
    long countByTenantId(@Param("tenantId") String tenantId);

    /**
     * Count active quota limits for a tenant
     */
    @Query("SELECT COUNT(q) FROM QuotaLimit q WHERE q.tenant.tenantId = :tenantId " +
           "AND q.isActive = true")
    long countActiveByTenantId(@Param("tenantId") String tenantId);

    /**
     * Count quota limits by service name
     */
    long countByServiceName(String serviceName);

    // ============================================================
    // Range Queries (for threshold checking)
    // ============================================================

    /**
     * Find quota limits with monthly limit above a threshold
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.monthlyLimit >= :threshold " +
           "AND q.isActive = true")
    List<QuotaLimit> findWithMonthlyLimitAbove(@Param("threshold") Integer threshold);

    /**
     * Find quota limits with monthly limit below a threshold
     */
    @Query("SELECT q FROM QuotaLimit q WHERE q.monthlyLimit <= :threshold " +
           "AND q.isActive = true")
    List<QuotaLimit> findWithMonthlyLimitBelow(@Param("threshold") Integer threshold);
}
