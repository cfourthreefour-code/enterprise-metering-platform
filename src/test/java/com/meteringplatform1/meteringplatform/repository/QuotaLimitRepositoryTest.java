package com.meteringplatform1.meteringplatform.repository;

import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@ContextConfiguration(classes = com.meteringplatform1.metering_platform.MeteringPlatformApplication.class)
@DisplayName("QuotaLimitRepository Tests")
class QuotaLimitRepositoryTest {

    @Autowired
    private QuotaLimitRepository quotaLimitRepository;

    @Autowired
    private TenantRepository tenantRepository;

    private Tenant tenant1;
    private Tenant tenant2;
    private QuotaLimit quota1;
    private QuotaLimit quota2;
    private QuotaLimit quota3;

    @BeforeEach
    void setUp() {
        quotaLimitRepository.deleteAll();
        tenantRepository.deleteAll();

        tenant1 = new Tenant("tenant-1", "Company A", "enterprise");
        tenant1.setStatus("active");
        tenant1 = tenantRepository.saveAndFlush(tenant1);

        tenant2 = new Tenant("tenant-2", "Company B", "professional");
        tenant2.setStatus("active");
        tenant2 = tenantRepository.saveAndFlush(tenant2);

        quota1 = new QuotaLimit();
        quota1.setTenant(tenant1);
        quota1.setServiceName("api");
        quota1.setMonthlyLimit(1000);
        quota1.setWarningThreshold(800);
        quota1.setIsActive(true);

        quota2 = new QuotaLimit();
        quota2.setTenant(tenant1);
        quota2.setServiceName("storage");
        quota2.setMonthlyLimit(500);
        quota2.setWarningThreshold(400);
        quota2.setIsActive(true);

        quota3 = new QuotaLimit();
        quota3.setTenant(tenant2);
        quota3.setServiceName("api");
        quota3.setMonthlyLimit(2000);
        quota3.setIsActive(false);

        quotaLimitRepository.saveAll(List.of(quota1, quota2, quota3));
    }

    @Test
    @DisplayName("Find by tenant ID and service name - should return quota")
    void findByTenantIdAndServiceName_Success_ReturnsQuota() {
        // When
        Optional<QuotaLimit> result = quotaLimitRepository.findByTenantIdAndServiceName("tenant-1", "api");

        // Then
        assertTrue(result.isPresent());
        assertEquals(1000, result.get().getMonthlyLimit());
        assertEquals("api", result.get().getServiceName());
    }

    @Test
    @DisplayName("Find by tenant ID - should return all quotas for tenant")
    void findByTenant_TenantId_Success_ReturnsAllQuotas() {
        // When
        List<QuotaLimit> result = quotaLimitRepository.findByTenant_TenantId("tenant-1");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(q -> "tenant-1".equals(q.getTenant().getTenantId())));
    }

    @Test
    @DisplayName("Find active quota limits - should return only active quotas")
    void findActiveByTenantId_Success_ReturnsActiveQuotas() {
        // When
        List<QuotaLimit> result = quotaLimitRepository.findActiveByTenantId("tenant-1");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(q -> Boolean.TRUE.equals(q.getIsActive())));
    }

    @Test
    @DisplayName("Find by is active true - should return all active quotas")
    void findByIsActiveTrue_Success_ReturnsActiveQuotas() {
        // When
        List<QuotaLimit> result = quotaLimitRepository.findByIsActiveTrue();

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(q -> Boolean.TRUE.equals(q.getIsActive())));
    }

    @Test
    @DisplayName("Exists by tenant ID and service name - should return true")
    void existsByTenantIdAndServiceName_Exists_ReturnsTrue() {
        // When
        boolean exists = quotaLimitRepository.existsByTenantIdAndServiceName("tenant-1", "api");

        // Then
        assertTrue(exists);
    }

    @Test
    @DisplayName("Count by tenant ID - should return correct count")
    void countByTenantId_Success_ReturnsCount() {
        // When
        long count = quotaLimitRepository.countByTenantId("tenant-1");

        // Then
        assertEquals(2, count);
    }
}
