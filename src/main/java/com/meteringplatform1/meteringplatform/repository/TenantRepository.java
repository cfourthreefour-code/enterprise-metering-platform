package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Tenant Repository - Data access for tenant management
 * 
 * Provides queries for multi-tenant operations including filtering by status,
 * tier, and search capabilities with pagination support.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {

    /**
     * Find tenants by status (active, suspended, trial)
     */
    List<Tenant> findByStatus(String status);

    /**
     * Find tenants by status with pagination
     */
    Page<Tenant> findByStatus(String status, Pageable pageable);

    /**
     * Find tenants by tier (starter, professional, enterprise)
     */
    List<Tenant> findByTier(String tier);

    /**
     * Find tenants by tier with pagination
     */
    Page<Tenant> findByTier(String tier, Pageable pageable);

    /**
     * Find tenants by status and tier
     */
    List<Tenant> findByStatusAndTier(String status, String tier);

    /**
     * Find tenants by status and tier with pagination
     */
    Page<Tenant> findByStatusAndTier(String status, String tier, Pageable pageable);

    /**
     * Search tenants by name (case-insensitive partial match)
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.tenantName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Tenant> searchByTenantName(@Param("name") String name);

    /**
     * Search tenants by name with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.tenantName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Tenant> searchByTenantName(@Param("name") String name, Pageable pageable);

    /**
     * Find tenant by contact email
     */
    Optional<Tenant> findByContactEmail(String contactEmail);

    /**
     * Check if tenant exists by tenant ID
     */
    boolean existsByTenantId(String tenantId);

    /**
     * Count tenants by status
     */
    long countByStatus(String status);

    /**
     * Count tenants by tier
     */
    long countByTier(String tier);

    /**
     * Get all active tenants
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = 'active' ORDER BY t.tenantName")
    List<Tenant> findAllActive();

    /**
     * Get all active tenants with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = 'active' ORDER BY t.tenantName")
    Page<Tenant> findAllActive(Pageable pageable);

    /**
     * Find tenants created after a specific timestamp
     */
    @Query("SELECT t FROM Tenant t WHERE t.createdAt >= :since ORDER BY t.createdAt DESC")
    List<Tenant> findCreatedAfter(@Param("since") java.time.Instant since);

    /**
     * Find tenants created after a specific timestamp with pagination
     */
    @Query("SELECT t FROM Tenant t WHERE t.createdAt >= :since ORDER BY t.createdAt DESC")
    Page<Tenant> findCreatedAfter(@Param("since") java.time.Instant since, Pageable pageable);
}
