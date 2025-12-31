package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.response.QuotaStatusResponse;
import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.repository.QuotaLimitRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuotaService Tests")
class QuotaServiceTest {

    @Mock
    private QuotaLimitRepository quotaLimitRepository;

    @Mock
    private UsageEventRepository usageEventRepository;

    @InjectMocks
    private QuotaServiceImpl quotaService;

    private QuotaLimit activeQuota;
    private QuotaLimit inactiveQuota;

    @BeforeEach
    void setUp() {
        Tenant tenant = new Tenant("test-tenant", "Test Company", "enterprise");
        
        activeQuota = new QuotaLimit();
        activeQuota.setLimitId(UUID.randomUUID());
        activeQuota.setTenant(tenant);
        activeQuota.setServiceName("api");
        activeQuota.setMonthlyLimit(1000);
        activeQuota.setWarningThreshold(800);
        activeQuota.setIsActive(true);

        inactiveQuota = new QuotaLimit();
        inactiveQuota.setLimitId(UUID.randomUUID());
        inactiveQuota.setTenant(tenant);
        inactiveQuota.setServiceName("api");
        inactiveQuota.setMonthlyLimit(1000);
        inactiveQuota.setIsActive(false);
    }

    @Test
    @DisplayName("Check quota - no quota configured - should return ok")
    void checkQuota_NoQuotaConfigured_ReturnsOk() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.empty());

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("ok", response.status());
        assertEquals("No quota configured", response.message());
        verify(usageEventRepository, never()).sumUnitsByTenantAndServiceSince(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Check quota - inactive quota - should return ok")
    void checkQuota_InactiveQuota_ReturnsOk() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(inactiveQuota));

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("ok", response.status());
        assertEquals("No quota configured", response.message());
    }

    @Test
    @DisplayName("Check quota - within limit - should return ok")
    void checkQuota_WithinLimit_ReturnsOk() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(activeQuota));
        when(usageEventRepository.sumUnitsByTenantAndServiceSince(anyString(), anyString(), any(Instant.class)))
                .thenReturn(500);

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("ok", response.status());
        assertEquals("Within quota", response.message());
        assertEquals(600, response.currentUsage()); // 500 + 100
        assertEquals(1000, response.limit());
    }

    @Test
    @DisplayName("Check quota - warning threshold reached - should return warning")
    void checkQuota_WarningThreshold_ReturnsWarning() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(activeQuota));
        when(usageEventRepository.sumUnitsByTenantAndServiceSince(anyString(), anyString(), any(Instant.class)))
                .thenReturn(750); // 750 + 100 = 850, which is >= 800 (warning threshold)

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("warning", response.status());
        assertTrue(response.message().contains("Approaching quota limit"));
        assertEquals(850, response.currentUsage());
    }

    @Test
    @DisplayName("Check quota - limit exceeded - should return exceeded")
    void checkQuota_LimitExceeded_ReturnsExceeded() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(activeQuota));
        when(usageEventRepository.sumUnitsByTenantAndServiceSince(anyString(), anyString(), any(Instant.class)))
                .thenReturn(950); // 950 + 100 = 1050, which exceeds 1000

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("exceeded", response.status());
        assertTrue(response.message().contains("Monthly quota exceeded"));
        assertEquals(1050, response.currentUsage());
    }

    @Test
    @DisplayName("Check quota - null current usage - should default to zero")
    void checkQuota_NullCurrentUsage_DefaultsToZero() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(activeQuota));
        when(usageEventRepository.sumUnitsByTenantAndServiceSince(anyString(), anyString(), any(Instant.class)))
                .thenReturn(null);

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", 100);

        // Then
        assertNotNull(response);
        assertEquals("ok", response.status());
        assertEquals(100, response.currentUsage()); // 0 + 100
    }

    @Test
    @DisplayName("Check quota - null new units - should default to zero")
    void checkQuota_NullNewUnits_DefaultsToZero() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(activeQuota));
        when(usageEventRepository.sumUnitsByTenantAndServiceSince(anyString(), anyString(), any(Instant.class)))
                .thenReturn(500);

        // When
        QuotaStatusResponse response = quotaService.checkQuota("test-tenant", "api", null);

        // Then
        assertNotNull(response);
        assertEquals(500, response.currentUsage()); // 500 + 0
    }
}
