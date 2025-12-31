package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.entity.UsageEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@ContextConfiguration(classes = com.meteringplatform1.metering_platform.MeteringPlatformApplication.class)
@DisplayName("UsageEventRepository Tests")
class UsageEventRepositoryTest {

    @Autowired
    private UsageEventRepository usageEventRepository;

    @Autowired
    private TenantRepository tenantRepository;

    private Tenant tenant1;
    private Tenant tenant2;
    private UsageEvent event1;
    private UsageEvent event2;
    private UsageEvent event3;

    @BeforeEach
    void setUp() {
        usageEventRepository.deleteAll();
        tenantRepository.deleteAll();

        tenant1 = new Tenant("tenant-1", "Company A", "enterprise");
        tenant1.setStatus("active");
        tenant1 = tenantRepository.saveAndFlush(tenant1);

        tenant2 = new Tenant("tenant-2", "Company B", "professional");
        tenant2.setStatus("active");
        tenant2 = tenantRepository.saveAndFlush(tenant2);

        event1 = new UsageEvent();
        event1.setTenant(tenant1);
        event1.setServiceName("api");
        event1.setUnitsConsumed(100);
        event1.setUnitPrice(new BigDecimal("0.000700"));
        event1.setCostEur(new BigDecimal("0.0700"));
        event1.setEventTimestamp(Instant.now().minusSeconds(3600)); // 1 hour ago

        event2 = new UsageEvent();
        event2.setTenant(tenant1);
        event2.setServiceName("api");
        event2.setUnitsConsumed(200);
        event2.setUnitPrice(new BigDecimal("0.000700"));
        event2.setCostEur(new BigDecimal("0.1400"));
        event2.setEventTimestamp(Instant.now().minusSeconds(1800)); // 30 minutes ago

        event3 = new UsageEvent();
        event3.setTenant(tenant2);
        event3.setServiceName("storage");
        event3.setUnitsConsumed(50);
        event3.setUnitPrice(new BigDecimal("0.035"));
        event3.setCostEur(new BigDecimal("1.7500"));
        event3.setEventTimestamp(Instant.now());

        usageEventRepository.saveAll(List.of(event1, event2, event3));
    }

    @Test
    @DisplayName("Find by tenant ID - should return all events for tenant")
    void findByTenant_TenantId_Success_ReturnsAllEvents() {
        // When
        List<UsageEvent> result = usageEventRepository.findByTenant_TenantId("tenant-1");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(e -> "tenant-1".equals(e.getTenant().getTenantId())));
    }

    @Test
    @DisplayName("Find by tenant ID and service name - should return filtered events")
    void findByTenant_TenantIdAndServiceName_Success_ReturnsFilteredEvents() {
        // When
        List<UsageEvent> result = usageEventRepository.findByTenant_TenantIdAndServiceName("tenant-1", "api");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(e -> "api".equals(e.getServiceName())));
    }

    @Test
    @DisplayName("Sum units by tenant and service since - should return correct sum")
    void sumUnitsByTenantAndServiceSince_Success_ReturnsSum() {
        // Given
        Instant since = Instant.now().minusSeconds(7200); // 2 hours ago

        // When
        Integer sum = usageEventRepository.sumUnitsByTenantAndServiceSince("tenant-1", "api", since);

        // Then
        assertEquals(300, sum); // 100 + 200
    }

    @Test
    @DisplayName("Sum units by tenant and service since - no events - should return zero")
    void sumUnitsByTenantAndServiceSince_NoEvents_ReturnsZero() {
        // Given
        Instant since = Instant.now().plusSeconds(3600); // Future time

        // When
        Integer sum = usageEventRepository.sumUnitsByTenantAndServiceSince("tenant-1", "api", since);

        // Then
        assertEquals(0, sum);
    }

    @Test
    @DisplayName("Sum total units - should return sum of all events")
    void sumTotalUnits_Success_ReturnsTotalSum() {
        // When
        Long total = usageEventRepository.sumTotalUnits();

        // Then
        assertEquals(350L, total); // 100 + 200 + 50
    }

    @Test
    @DisplayName("Sum total cost - should return sum of all costs")
    void sumTotalCost_Success_ReturnsTotalCost() {
        // When
        java.math.BigDecimal total = usageEventRepository.sumTotalCost();

        // Then
        assertTrue(total.compareTo(new BigDecimal("1.96")) == 0); // 0.07 + 0.14 + 1.75
    }

    @Test
    @DisplayName("Count distinct tenants - should return correct count")
    void countDistinctTenants_Success_ReturnsCount() {
        // When
        Long count = usageEventRepository.countDistinctTenants();

        // Then
        assertEquals(2L, count);
    }
}
