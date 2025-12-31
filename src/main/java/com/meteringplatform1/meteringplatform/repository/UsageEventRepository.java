package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.UsageEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Usage Event Repository - Data access for metering events
 * 
 * Provides queries for usage tracking, aggregation, analytics, and invoice generation.
 * Supports date range queries, service filtering, and tenant isolation.
 */
@Repository
public interface UsageEventRepository extends JpaRepository<UsageEvent, UUID> {

    // ============================================================
    // Basic Query Methods (by Tenant)
    // ============================================================

    /**
     * Find all usage events for a tenant
     */
    @Query("SELECT e FROM UsageEvent e JOIN FETCH e.tenant WHERE e.tenant.tenantId = :tenantId")
    List<UsageEvent> findByTenant_TenantId(@Param("tenantId") String tenantId);

    /**
     * Find all usage events for a tenant with pagination
     * Note: JOIN FETCH cannot be used with pagination, so tenant will be loaded separately if needed
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId")
    Page<UsageEvent> findByTenant_TenantId(@Param("tenantId") String tenantId, Pageable pageable);

    /**
     * Find usage events by tenant and date range
     */
    @Query("SELECT e FROM UsageEvent e JOIN FETCH e.tenant WHERE e.tenant.tenantId = :tenantId " +
           "AND e.eventTimestamp >= :start AND e.eventTimestamp <= :end " +
           "ORDER BY e.eventTimestamp DESC")
    List<UsageEvent> findByTenantIdAndEventTimestampBetween(
            @Param("tenantId") String tenantId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    /**
     * Find usage events by tenant and date range with pagination
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId " +
           "AND e.eventTimestamp >= :start AND e.eventTimestamp <= :end " +
           "ORDER BY e.eventTimestamp DESC")
    Page<UsageEvent> findByTenantIdAndEventTimestampBetween(
            @Param("tenantId") String tenantId,
            @Param("start") Instant start,
            @Param("end") Instant end,
            Pageable pageable);

    /**
     * Find usage events by tenant and service name
     */
    @Query("SELECT e FROM UsageEvent e JOIN FETCH e.tenant WHERE e.tenant.tenantId = :tenantId AND e.serviceName = :serviceName")
    List<UsageEvent> findByTenant_TenantIdAndServiceName(@Param("tenantId") String tenantId, @Param("serviceName") String serviceName);

    /**
     * Find usage events by tenant and service name with pagination
     */
    Page<UsageEvent> findByTenant_TenantIdAndServiceName(String tenantId, String serviceName, Pageable pageable);

    /**
     * Find usage events by tenant, service, and date range
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId " +
           "AND e.serviceName = :serviceName " +
           "AND e.eventTimestamp >= :start AND e.eventTimestamp <= :end " +
           "ORDER BY e.eventTimestamp DESC")
    List<UsageEvent> findByTenantIdAndServiceNameAndEventTimestampBetween(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName,
            @Param("start") Instant start,
            @Param("end") Instant end);

    // ============================================================
    // Aggregation Queries (for Quota Checking)
    // ============================================================

    /**
     * Sum units consumed by tenant and service since a specific timestamp
     * Used for quota checking
     */
    @Query("SELECT COALESCE(SUM(e.unitsConsumed), 0) " +
           "FROM UsageEvent e " +
           "WHERE e.tenant.tenantId = :tenantId " +
           "AND e.serviceName = :serviceName " +
           "AND e.eventTimestamp >= :since")
    Integer sumUnitsByTenantAndServiceSince(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName,
            @Param("since") Instant since);

    /**
     * Sum units consumed by tenant since a specific timestamp
     */
    @Query("SELECT COALESCE(SUM(e.unitsConsumed), 0) " +
           "FROM UsageEvent e " +
           "WHERE e.tenant.tenantId = :tenantId " +
           "AND e.eventTimestamp >= :since")
    Integer sumUnitsByTenantSince(
            @Param("tenantId") String tenantId,
            @Param("since") Instant since);

    /**
     * Sum cost by tenant and service since a specific timestamp
     */
    @Query("SELECT COALESCE(SUM(e.costEur), 0) " +
           "FROM UsageEvent e " +
           "WHERE e.tenant.tenantId = :tenantId " +
           "AND e.serviceName = :serviceName " +
           "AND e.eventTimestamp >= :since")
    BigDecimal sumCostByTenantAndServiceSince(
            @Param("tenantId") String tenantId,
            @Param("serviceName") String serviceName,
            @Param("since") Instant since);

    // ============================================================
    // Invoice Generation Queries
    // ============================================================

    /**
     * Generate invoice for a specific tenant and date range
     * Note: This uses the existing InvoiceDTO from the model package
     */
    @Query("""
        SELECT new com.meteringplatform.model.dto.InvoiceDTO(
            t.tenantId,
            t.tenantName,
            :start,
            :end,
            COALESCE(SUM(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN e.unitsConsumed ELSE 0 END), 0L),
            COALESCE(SUM(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN e.costEur ELSE 0 END), 0),
            COUNT(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN 1 END),
            t.tier
        )
        FROM Tenant t
        LEFT JOIN t.usageEvents e
        WHERE t.tenantId = :tenantId
        GROUP BY t.tenantId, t.tenantName, t.tier
        """)
    com.meteringplatform.model.dto.InvoiceDTO generateInvoiceWithDates(
            @Param("tenantId") String tenantId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    /**
     * Convenience method to generate invoice with LocalDate range
     */
    default com.meteringplatform.model.dto.InvoiceDTO generateInvoice(
            String tenantId, LocalDate start, LocalDate end) {
        return generateInvoiceWithDates(
                tenantId,
                start,
                end,
                start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant(),
                end.atTime(23, 59, 59).atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }

    /**
     * Generate invoices for all active tenants in a date range
     */
    @Query("""
        SELECT new com.meteringplatform.model.dto.InvoiceDTO(
            t.tenantId,
            t.tenantName,
            :start,
            :end,
            COALESCE(SUM(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN e.unitsConsumed ELSE 0 END), 0L),
            COALESCE(SUM(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN e.costEur ELSE 0 END), 0),
            COUNT(CASE WHEN e.eventTimestamp >= :startTime AND e.eventTimestamp <= :endTime THEN 1 END),
            t.tier
        )
        FROM Tenant t
        LEFT JOIN t.usageEvents e
        WHERE t.status = 'active'
        GROUP BY t.tenantId, t.tenantName, t.tier
        ORDER BY t.tenantName
        """)
    List<com.meteringplatform.model.dto.InvoiceDTO> generateAllInvoicesWithDates(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    /**
     * Convenience method to generate all invoices with LocalDate range
     */
    default List<com.meteringplatform.model.dto.InvoiceDTO> generateAllInvoices(
            LocalDate start, LocalDate end) {
        return generateAllInvoicesWithDates(
                start,
                end,
                start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant(),
                end.atTime(23, 59, 59).atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }

    // ============================================================
    // System-Wide Metrics Queries
    // ============================================================

    /**
     * Sum total units consumed across all tenants
     */
    @Query("SELECT COALESCE(SUM(e.unitsConsumed), 0) FROM UsageEvent e")
    Long sumTotalUnits();

    /**
     * Sum total cost across all tenants
     */
    @Query("SELECT COALESCE(SUM(e.costEur), 0) FROM UsageEvent e")
    BigDecimal sumTotalCost();

    /**
     * Count distinct tenants that have usage events
     */
    @Query("SELECT COUNT(DISTINCT e.tenant.tenantId) FROM UsageEvent e")
    Long countDistinctTenants();

    /**
     * Count total usage events
     */
    long count();

    // ============================================================
    // Usage Breakdown Queries
    // ============================================================

    /**
     * Get usage breakdown by service for a tenant in a date range
     * Returns native query result as Map for flexibility
     */
    @Query(value = """
        SELECT
            e.service_name as service,
            COUNT(*) as eventCount,
            COALESCE(SUM(e.units_consumed), 0) as totalUnits,
            COALESCE(SUM(e.cost_eur), 0) as totalCost
        FROM usage_events e
        WHERE e.tenant_id = :tenantId
          AND e.event_timestamp >= :start
          AND e.event_timestamp <= :end
        GROUP BY e.service_name
        ORDER BY totalUnits DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getUsageBreakdownByService(
            @Param("tenantId") String tenantId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    /**
     * Get usage breakdown by service for a tenant in a date range (convenience method)
     */
    default List<Map<String, Object>> getUsageBreakdownByService(
            String tenantId, LocalDate start, LocalDate end) {
        return getUsageBreakdownByService(
                tenantId,
                start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant(),
                end.atTime(23, 59, 59).atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }

    /**
     * Get daily usage summary for a tenant in a date range
     */
    @Query(value = """
        SELECT
            DATE(e.event_timestamp) as date,
            COUNT(*) as eventCount,
            COALESCE(SUM(e.units_consumed), 0) as totalUnits,
            COALESCE(SUM(e.cost_eur), 0) as totalCost
        FROM usage_events e
        WHERE e.tenant_id = :tenantId
          AND e.event_timestamp >= :start
          AND e.event_timestamp <= :end
        GROUP BY DATE(e.event_timestamp)
        ORDER BY date DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getDailyUsageSummary(
            @Param("tenantId") String tenantId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    // ============================================================
    // Advanced Filtering Queries
    // ============================================================

    /**
     * Find usage events by operation type
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId " +
           "AND e.operation = :operation " +
           "ORDER BY e.eventTimestamp DESC")
    List<UsageEvent> findByTenantIdAndOperation(
            @Param("tenantId") String tenantId,
            @Param("operation") String operation);

    /**
     * Find usage events by user ID
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId " +
           "AND e.userId = :userId " +
           "ORDER BY e.eventTimestamp DESC")
    List<UsageEvent> findByTenantIdAndUserId(
            @Param("tenantId") String tenantId,
            @Param("userId") String userId);

    /**
     * Find usage events by user ID with pagination
     */
    @Query("SELECT e FROM UsageEvent e WHERE e.tenant.tenantId = :tenantId " +
           "AND e.userId = :userId " +
           "ORDER BY e.eventTimestamp DESC")
    Page<UsageEvent> findByTenantIdAndUserId(
            @Param("tenantId") String tenantId,
            @Param("userId") String userId,
            Pageable pageable);
}
