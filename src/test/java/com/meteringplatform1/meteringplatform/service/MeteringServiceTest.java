package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateUsageEventRequest;
import com.meteringplatform1.meteringplatform.dto.response.QuotaStatusResponse;
import com.meteringplatform1.meteringplatform.dto.response.UsageRecordedResponse;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.entity.UsageEvent;
import com.meteringplatform1.meteringplatform.exception.QuotaExceededException;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import com.meteringplatform1.meteringplatform.repository.UsageEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MeteringService Tests")
class MeteringServiceTest {

    @Mock
    private UsageEventRepository usageEventRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private BillingService billingService;

    @Mock
    private QuotaService quotaService;

    @InjectMocks
    private MeteringServiceImpl meteringService;

    private Tenant testTenant;
    private UsageEvent testEvent;
    private CreateUsageEventRequest request;

    @BeforeEach
    void setUp() {
        testTenant = new Tenant("test-tenant", "Test Company", "enterprise");
        testEvent = new UsageEvent();
        testEvent.setEventId(UUID.randomUUID());
        testEvent.setTenant(testTenant);
        testEvent.setServiceName("api");
        testEvent.setUnitsConsumed(100);
        testEvent.setCostEur(new BigDecimal("0.0700"));
        testEvent.setUnitPrice(new BigDecimal("0.000700"));
        testEvent.setEventTimestamp(Instant.now());

        request = new CreateUsageEventRequest(
                "test-tenant",
                "api",
                100,
                "test_operation",
                "user123"
        );
    }

    @Test
    @DisplayName("Record usage - success - should save and return response")
    void recordUsage_Success_ReturnsResponse() {
        // Given
        QuotaStatusResponse quotaStatus = new QuotaStatusResponse("ok", "Within quota", 100, 1000, 10.0);
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaService.checkQuota("test-tenant", "api", 100)).thenReturn(quotaStatus);
        when(billingService.getUnitPrice("test-tenant", "api")).thenReturn(new BigDecimal("0.000700"));
        when(billingService.calculateCost("test-tenant", "api", 100)).thenReturn(new BigDecimal("0.0700"));
        when(usageEventRepository.save(any(UsageEvent.class))).thenReturn(testEvent);

        // When
        UsageRecordedResponse response = meteringService.recordUsage(request);

        // Then
        assertNotNull(response);
        assertEquals("success", response.status());
        assertEquals("Usage recorded successfully", response.message());
        assertEquals(100, response.unitsConsumed());
        verify(quotaService).checkQuota("test-tenant", "api", 100);
        verify(billingService).calculateCost("test-tenant", "api", 100);
        verify(usageEventRepository).save(any(UsageEvent.class));
    }

    @Test
    @DisplayName("Record usage - quota warning - should return warning status")
    void recordUsage_QuotaWarning_ReturnsWarningStatus() {
        // Given
        QuotaStatusResponse quotaStatus = new QuotaStatusResponse(
                "warning",
                "Approaching quota limit (85% used)",
                850,
                1000,
                85.0
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaService.checkQuota("test-tenant", "api", 100)).thenReturn(quotaStatus);
        when(billingService.getUnitPrice("test-tenant", "api")).thenReturn(new BigDecimal("0.000700"));
        when(billingService.calculateCost("test-tenant", "api", 100)).thenReturn(new BigDecimal("0.0700"));
        when(usageEventRepository.save(any(UsageEvent.class))).thenReturn(testEvent);

        // When
        UsageRecordedResponse response = meteringService.recordUsage(request);

        // Then
        assertNotNull(response);
        assertEquals("quota_warning", response.status());
        assertTrue(response.message().contains("Approaching quota limit"));
    }

    @Test
    @DisplayName("Record usage - quota exceeded - should throw exception")
    void recordUsage_QuotaExceeded_ThrowsException() {
        // Given
        QuotaStatusResponse quotaStatus = new QuotaStatusResponse(
                "exceeded",
                "Monthly quota exceeded. Limit: 1000, Projected: 1100",
                1100,
                1000,
                110.0
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaService.checkQuota("test-tenant", "api", 100)).thenReturn(quotaStatus);

        // When & Then
        assertThrows(QuotaExceededException.class, () -> {
            meteringService.recordUsage(request);
        });
        verify(usageEventRepository, never()).save(any(UsageEvent.class));
    }

    @Test
    @DisplayName("Record usage - tenant not found - should throw exception")
    void recordUsage_TenantNotFound_ThrowsException() {
        // Given
        when(tenantRepository.findById("unknown-tenant")).thenReturn(Optional.empty());

        // When & Then
        CreateUsageEventRequest invalidRequest = new CreateUsageEventRequest(
                "unknown-tenant",
                "api",
                100,
                null,
                null
        );
        assertThrows(ResourceNotFoundException.class, () -> {
            meteringService.recordUsage(invalidRequest);
        });
        verify(quotaService, never()).checkQuota(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Get usage events - should return paginated list")
    void getUsageEvents_Success_ReturnsPaginatedList() {
        // Given
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 20);
        org.springframework.data.domain.Page<UsageEvent> page = new org.springframework.data.domain.PageImpl<>(
                List.of(testEvent), pageable, 1
        );
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(usageEventRepository.findByTenant_TenantId("test-tenant", pageable)).thenReturn(page);

        // When
        var response = meteringService.getUsageEvents("test-tenant", pageable);

        // Then
        assertNotNull(response);
        assertEquals(1, response.events().size());
        verify(usageEventRepository).findByTenant_TenantId("test-tenant", pageable);
    }

    @Test
    @DisplayName("Get usage events by date range - should return filtered list")
    void getUsageEventsByDateRange_Success_ReturnsFilteredList() {
        // Given
        Instant start = Instant.now().minusSeconds(86400); // 1 day ago
        Instant end = Instant.now();
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(usageEventRepository.findByTenantIdAndEventTimestampBetween("test-tenant", start, end))
                .thenReturn(List.of(testEvent));

        // When
        var response = meteringService.getUsageEventsByDateRange("test-tenant", start, end);

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(usageEventRepository).findByTenantIdAndEventTimestampBetween("test-tenant", start, end);
    }

    @Test
    @DisplayName("Get usage events by service - should return filtered list")
    void getUsageEventsByService_Success_ReturnsFilteredList() {
        // Given
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(usageEventRepository.findByTenant_TenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(List.of(testEvent));

        // When
        var response = meteringService.getUsageEventsByService("test-tenant", "api");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(usageEventRepository).findByTenant_TenantIdAndServiceName("test-tenant", "api");
    }
}
