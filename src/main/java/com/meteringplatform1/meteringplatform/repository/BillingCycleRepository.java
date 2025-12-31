package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.BillingCycle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Billing Cycle Repository - Data access for invoice aggregation
 * 
 * Provides queries for billing cycles including finding by tenant, date ranges,
 * invoice status, and period matching with pagination support.
 */
@Repository
public interface BillingCycleRepository extends JpaRepository<BillingCycle, UUID> {

    // ============================================================
    // Basic Query Methods (by Tenant)
    // ============================================================

    /**
     * Find all billing cycles for a tenant
     */
    List<BillingCycle> findByTenant_TenantId(String tenantId);

    /**
     * Find all billing cycles for a tenant with pagination
     */
    Page<BillingCycle> findByTenant_TenantId(String tenantId, Pageable pageable);

    /**
     * Find billing cycles for a tenant ordered by period start (newest first)
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findByTenantIdOrderByPeriodStartDesc(@Param("tenantId") String tenantId);

    /**
     * Find billing cycles for a tenant ordered by period start with pagination
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "ORDER BY bc.periodStart DESC")
    Page<BillingCycle> findByTenantIdOrderByPeriodStartDesc(
            @Param("tenantId") String tenantId, Pageable pageable);

    // ============================================================
    // Invoice Status Queries
    // ============================================================

    /**
     * Find billing cycles by invoice status
     */
    List<BillingCycle> findByInvoiceStatus(String invoiceStatus);

    /**
     * Find billing cycles by invoice status with pagination
     */
    Page<BillingCycle> findByInvoiceStatus(String invoiceStatus, Pageable pageable);

    /**
     * Find billing cycles by tenant and invoice status
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.invoiceStatus = :invoiceStatus " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findByTenantIdAndInvoiceStatus(
            @Param("tenantId") String tenantId,
            @Param("invoiceStatus") String invoiceStatus);

    /**
     * Find billing cycles by tenant and invoice status with pagination
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.invoiceStatus = :invoiceStatus " +
           "ORDER BY bc.periodStart DESC")
    Page<BillingCycle> findByTenantIdAndInvoiceStatus(
            @Param("tenantId") String tenantId,
            @Param("invoiceStatus") String invoiceStatus,
            Pageable pageable);

    /**
     * Find all draft invoices
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.invoiceStatus = 'draft' " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findAllDraftInvoices();

    /**
     * Find all draft invoices with pagination
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.invoiceStatus = 'draft' " +
           "ORDER BY bc.periodStart DESC")
    Page<BillingCycle> findAllDraftInvoices(Pageable pageable);

    /**
     * Find all issued invoices
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.invoiceStatus = 'issued' " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findAllIssuedInvoices();

    /**
     * Find all overdue invoices
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.invoiceStatus = 'overdue' " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findAllOverdueInvoices();

    /**
     * Find all paid invoices
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.invoiceStatus = 'paid' " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findAllPaidInvoices();

    // ============================================================
    // Period/Date Range Queries
    // ============================================================

    /**
     * Find billing cycle by tenant, period start, and period end
     * Used to check if a billing cycle already exists for a period
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.periodStart = :periodStart " +
           "AND bc.periodEnd = :periodEnd")
    Optional<BillingCycle> findByTenantIdAndPeriod(
            @Param("tenantId") String tenantId,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd);

    /**
     * Find billing cycles that overlap with a date range
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.periodStart <= :endDate " +
           "AND bc.periodEnd >= :startDate " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findOverlappingPeriods(
            @Param("tenantId") String tenantId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find billing cycles for a specific date (where date falls within period)
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.periodStart <= :date " +
           "AND bc.periodEnd >= :date " +
           "ORDER BY bc.periodStart DESC")
    List<BillingCycle> findForDate(
            @Param("tenantId") String tenantId,
            @Param("date") LocalDate date);

    /**
     * Find billing cycles with period start after a specific date
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.periodStart >= :startDate " +
           "ORDER BY bc.periodStart ASC")
    List<BillingCycle> findWithPeriodStartAfter(
            @Param("tenantId") String tenantId,
            @Param("startDate") LocalDate startDate);

    /**
     * Find billing cycles with period end before a specific date
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.periodEnd <= :endDate " +
           "ORDER BY bc.periodEnd DESC")
    List<BillingCycle> findWithPeriodEndBefore(
            @Param("tenantId") String tenantId,
            @Param("endDate") LocalDate endDate);

    /**
     * Find the most recent billing cycle for a tenant
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "ORDER BY bc.periodStart DESC LIMIT 1")
    Optional<BillingCycle> findMostRecentByTenantId(@Param("tenantId") String tenantId);

    /**
     * Find the oldest billing cycle for a tenant
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "ORDER BY bc.periodStart ASC LIMIT 1")
    Optional<BillingCycle> findOldestByTenantId(@Param("tenantId") String tenantId);

    // ============================================================
    // Invoice Number Queries
    // ============================================================

    /**
     * Find billing cycle by invoice number
     */
    Optional<BillingCycle> findByInvoiceNumber(String invoiceNumber);

    /**
     * Check if invoice number exists
     */
    boolean existsByInvoiceNumber(String invoiceNumber);

    // ============================================================
    // Aggregation and Summary Queries
    // ============================================================

    /**
     * Count billing cycles for a tenant
     */
    @Query("SELECT COUNT(bc) FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId")
    long countByTenantId(@Param("tenantId") String tenantId);

    /**
     * Count billing cycles by invoice status
     */
    long countByInvoiceStatus(String invoiceStatus);

    /**
     * Count billing cycles by tenant and invoice status
     */
    @Query("SELECT COUNT(bc) FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.invoiceStatus = :invoiceStatus")
    long countByTenantIdAndInvoiceStatus(
            @Param("tenantId") String tenantId,
            @Param("invoiceStatus") String invoiceStatus);

    /**
     * Sum total cost for a tenant across all billing cycles
     */
    @Query("SELECT COALESCE(SUM(bc.totalCostEur), 0) FROM BillingCycle bc " +
           "WHERE bc.tenant.tenantId = :tenantId")
    java.math.BigDecimal sumTotalCostByTenantId(@Param("tenantId") String tenantId);

    /**
     * Sum total cost for a tenant by invoice status
     */
    @Query("SELECT COALESCE(SUM(bc.totalCostEur), 0) FROM BillingCycle bc " +
           "WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.invoiceStatus = :invoiceStatus")
    java.math.BigDecimal sumTotalCostByTenantIdAndStatus(
            @Param("tenantId") String tenantId,
            @Param("invoiceStatus") String invoiceStatus);

    /**
     * Sum total units for a tenant across all billing cycles
     */
    @Query("SELECT COALESCE(SUM(bc.totalUnits), 0) FROM BillingCycle bc " +
           "WHERE bc.tenant.tenantId = :tenantId")
    Long sumTotalUnitsByTenantId(@Param("tenantId") String tenantId);

    // ============================================================
    // Generated Date Queries
    // ============================================================

    /**
     * Find billing cycles generated after a specific timestamp
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.generatedAt >= :since " +
           "ORDER BY bc.generatedAt DESC")
    List<BillingCycle> findGeneratedAfter(@Param("since") java.time.Instant since);

    /**
     * Find billing cycles generated after a specific timestamp with pagination
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.generatedAt >= :since " +
           "ORDER BY bc.generatedAt DESC")
    Page<BillingCycle> findGeneratedAfter(
            @Param("since") java.time.Instant since, Pageable pageable);

    /**
     * Find billing cycles by tenant generated after a specific timestamp
     */
    @Query("SELECT bc FROM BillingCycle bc WHERE bc.tenant.tenantId = :tenantId " +
           "AND bc.generatedAt >= :since " +
           "ORDER BY bc.generatedAt DESC")
    List<BillingCycle> findGeneratedAfterByTenantId(
            @Param("tenantId") String tenantId,
            @Param("since") java.time.Instant since);
}
