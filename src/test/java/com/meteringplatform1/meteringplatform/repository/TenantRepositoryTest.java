package com.meteringplatform1.meteringplatform.repository;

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
@DisplayName("TenantRepository Tests")
class TenantRepositoryTest {

    @Autowired
    private TenantRepository tenantRepository;

    private Tenant tenant1;
    private Tenant tenant2;
    private Tenant tenant3;

    @BeforeEach
    void setUp() {
        tenantRepository.deleteAll();

        tenant1 = new Tenant("tenant-1", "Company A", "enterprise");
        tenant1.setStatus("active");
        tenant1.setContactEmail("a@example.com");

        tenant2 = new Tenant("tenant-2", "Company B", "professional");
        tenant2.setStatus("active");
        tenant2.setContactEmail("b@example.com");

        tenant3 = new Tenant("tenant-3", "Company C", "starter");
        tenant3.setStatus("suspended");
        tenant3.setContactEmail("c@example.com");

        tenantRepository.saveAll(List.of(tenant1, tenant2, tenant3));
    }

    @Test
    @DisplayName("Find by ID - should return tenant")
    void findById_Success_ReturnsTenant() {
        // When
        Optional<Tenant> result = tenantRepository.findById("tenant-1");

        // Then
        assertTrue(result.isPresent());
        assertEquals("Company A", result.get().getTenantName());
        assertEquals("enterprise", result.get().getTier());
    }

    @Test
    @DisplayName("Find by status - should return filtered tenants")
    void findByStatus_Success_ReturnsFilteredTenants() {
        // When
        List<Tenant> result = tenantRepository.findByStatus("active");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> "active".equals(t.getStatus())));
    }

    @Test
    @DisplayName("Find by tier - should return filtered tenants")
    void findByTier_Success_ReturnsFilteredTenants() {
        // When
        List<Tenant> result = tenantRepository.findByTier("enterprise");

        // Then
        assertEquals(1, result.size());
        assertEquals("enterprise", result.get(0).getTier());
    }

    @Test
    @DisplayName("Find by status and tier - should return filtered tenants")
    void findByStatusAndTier_Success_ReturnsFilteredTenants() {
        // When
        List<Tenant> result = tenantRepository.findByStatusAndTier("active", "professional");

        // Then
        assertEquals(1, result.size());
        assertEquals("professional", result.get(0).getTier());
        assertEquals("active", result.get(0).getStatus());
    }

    @Test
    @DisplayName("Search by tenant name - should return matching tenants")
    void searchByTenantName_Success_ReturnsMatchingTenants() {
        // When
        List<Tenant> result = tenantRepository.searchByTenantName("Company");

        // Then
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("Find by contact email - should return tenant")
    void findByContactEmail_Success_ReturnsTenant() {
        // When
        Optional<Tenant> result = tenantRepository.findByContactEmail("a@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("tenant-1", result.get().getTenantId());
    }

    @Test
    @DisplayName("Exists by tenant ID - should return true")
    void existsByTenantId_Exists_ReturnsTrue() {
        // When
        boolean exists = tenantRepository.existsByTenantId("tenant-1");

        // Then
        assertTrue(exists);
    }

    @Test
    @DisplayName("Count by status - should return correct count")
    void countByStatus_Success_ReturnsCount() {
        // When
        long count = tenantRepository.countByStatus("active");

        // Then
        assertEquals(2, count);
    }

    @Test
    @DisplayName("Count by tier - should return correct count")
    void countByTier_Success_ReturnsCount() {
        // When
        long count = tenantRepository.countByTier("enterprise");

        // Then
        assertEquals(1, count);
    }
}
