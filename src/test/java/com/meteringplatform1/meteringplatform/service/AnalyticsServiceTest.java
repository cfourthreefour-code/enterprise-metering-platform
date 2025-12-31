package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.response.InvoiceResponse;
import com.meteringplatform1.meteringplatform.dto.response.SystemMetricsResponse;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AnalyticsService Tests")
class AnalyticsServiceTest {

    @Mock
    private UsageEventRepository usageEventRepository;

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("Generate invoice - success - should return invoice")
    void generateInvoice_Success_ReturnsInvoice() {
        // Given
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now();
        com.meteringplatform.model.dto.InvoiceDTO invoiceDTO = new com.meteringplatform.model.dto.InvoiceDTO(
                "test-tenant",
                "Test Company",
                start,
                end,
                1000L,
                new BigDecimal("70.00"),
                10L,
                "enterprise"
        );
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(usageEventRepository.generateInvoice("test-tenant", start, end)).thenReturn(invoiceDTO);

        // When
        InvoiceResponse response = analyticsService.generateInvoice("test-tenant", start, end);

        // Then
        assertNotNull(response);
        assertEquals("test-tenant", response.tenantId());
        assertEquals(1000, response.totalUnits());
        verify(usageEventRepository).generateInvoice("test-tenant", start, end);
    }

    @Test
    @DisplayName("Generate invoice - tenant not found - should throw exception")
    void generateInvoice_TenantNotFound_ThrowsException() {
        // Given
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now();
        when(tenantRepository.existsByTenantId("unknown-tenant")).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            analyticsService.generateInvoice("unknown-tenant", start, end);
        });
    }

    @Test
    @DisplayName("Get system metrics - success - should return metrics")
    void getSystemMetrics_Success_ReturnsMetrics() {
        // Given
        when(usageEventRepository.count()).thenReturn(100L);
        when(usageEventRepository.sumTotalUnits()).thenReturn(50000L);
        when(usageEventRepository.sumTotalCost()).thenReturn(new BigDecimal("350.00"));
        when(usageEventRepository.countDistinctTenants()).thenReturn(5L);

        // When
        SystemMetricsResponse response = analyticsService.getSystemMetrics();

        // Then
        assertNotNull(response);
        assertEquals(100L, response.totalEvents());
        assertEquals(50000L, response.totalUnits());
        assertEquals(new BigDecimal("350.00"), response.totalRevenue());
        assertEquals(5L, response.activeTenants());
    }

    @Test
    @DisplayName("Get system metrics - null values - should handle gracefully")
    void getSystemMetrics_NullValues_HandlesGracefully() {
        // Given
        when(usageEventRepository.count()).thenReturn(0L);
        when(usageEventRepository.sumTotalUnits()).thenReturn(null);
        when(usageEventRepository.sumTotalCost()).thenReturn(null);
        when(usageEventRepository.countDistinctTenants()).thenReturn(null);

        // When
        SystemMetricsResponse response = analyticsService.getSystemMetrics();

        // Then
        assertNotNull(response);
        assertEquals(0L, response.totalUnits());
        assertEquals(BigDecimal.ZERO, response.totalRevenue());
        assertEquals(0L, response.activeTenants());
    }

    @Test
    @DisplayName("Get usage breakdown by service - success - should return breakdown")
    void getUsageBreakdownByService_Success_ReturnsBreakdown() {
        // Given
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now();
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(usageEventRepository.getUsageBreakdownByService(anyString(), any(java.time.Instant.class), any(java.time.Instant.class)))
                .thenReturn(List.of(Map.of("service", "api", "totalUnits", 1000)));

        // When
        List<Map<String, Object>> response = analyticsService.getUsageBreakdownByService("test-tenant", start, end);

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(usageEventRepository).getUsageBreakdownByService(anyString(), any(java.time.Instant.class), any(java.time.Instant.class));
    }
}
