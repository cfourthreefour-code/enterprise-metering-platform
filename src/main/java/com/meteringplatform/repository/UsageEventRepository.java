package com.meteringplatform.repository;

import com.meteringplatform.model.UsageEvent;
import com.meteringplatform.model.dto.InvoiceDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface UsageEventRepository extends JpaRepository<UsageEvent, Long> {

    List<UsageEvent> findByTenantIdAndEventTimestampBetween(
            String tenantId,LocalDateTime start,LocalDateTime end);


    @Query("SELECT COALESCE(SUM(e.unitsConsumed), 0) FROM UsageEvent e " +
           "WHERE e.tenantId = :tenantId AND e.serviceName = :serviceName " +
           "AND e.eventTimestamp >= :since")
    Integer sumUnitsByTenantAndServiceSince(@Param("tenantId") String tenantId,
                                            @Param("serviceName") String serviceName,
                                            @Param("since") LocalDateTime since);

    @Query("""
        SELECT new com.meteringplatform.model.dto.InvoiceDTO(
            t.tenantId,
            t.tenantName,
            :start,
            :end,
            COALESCE(SUM(e.unitsConsumed), 0L),
            COALESCE(SUM(e.costEur), 0),
            COUNT(e),
            t.tier
        )
        FROM Tenant t
        LEFT JOIN UsageEvent e ON e.tenantId = t.tenantId
            AND e.eventTimestamp >= :startTime
            AND e.eventTimestamp <= :endTime
        WHERE t.tenantId = :tenantId
        GROUP BY t.tenantId, t.tenantName, t.tier
        """)
    InvoiceDTO generateInvoiceWithDates(
            @Param("tenantId") String tenantId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    default InvoiceDTO generateInvoice(String tenantId, LocalDate start, LocalDate end) {
        return generateInvoiceWithDates(
            tenantId, start, end, start.atStartOfDay(), end.atTime(23, 59, 59));
    }


    @Query("""
        SELECT new com.meteringplatform.model.dto.InvoiceDTO(
            t.tenantId,
            t.tenantName,
            :start,
            :end,
            COALESCE(SUM(e.unitsConsumed), 0L),
            COALESCE(SUM(e.costEur), 0),
            COUNT(e),
            t.tier
        )
        FROM Tenant t
        LEFT JOIN UsageEvent e ON e.tenantId = t.tenantId
            AND e.eventTimestamp >= :startTime
            AND e.eventTimestamp <= :endTime
        WHERE t.status = 'active'
        GROUP BY t.tenantId, t.tenantName, t.tier
        """)
    List<InvoiceDTO> generateAllInvoicesWithDates(@Param("start") LocalDate start,
                                                   @Param("end") LocalDate end,
                                                   @Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime);

    default List<InvoiceDTO> generateAllInvoices(LocalDate start, LocalDate end) {
        return generateAllInvoicesWithDates(
            start, end, start.atStartOfDay(), end.atTime(23, 59, 59));
    }

    @Query("SELECT COALESCE(SUM(e.unitsConsumed), 0) FROM UsageEvent e")
    Long sumTotalUnits();

    @Query( "SELECT COALESCE(SUM(e.costEur), 0) FROM UsageEvent e" )
    BigDecimal sumTotalCost();

    @Query("SELECT COUNT(DISTINCT e.tenantId) FROM UsageEvent e")
    Long countDistinctTenants();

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
        """,nativeQuery = true)
    List<Map<String,Object>> getUsageBreakdownByService(@Param("tenantId") String tenantId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
