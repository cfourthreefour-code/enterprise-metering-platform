package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BillingService Tests")
class BillingServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private BillingServiceImpl billingService;

    private Tenant enterpriseTenant;
    private Tenant professionalTenant;
    private Tenant starterTenant;

    @BeforeEach
    void setUp() {
        enterpriseTenant = new Tenant("enterprise-tenant", "Enterprise Corp", "enterprise");
        professionalTenant = new Tenant("professional-tenant", "Professional Inc", "professional");
        starterTenant = new Tenant("starter-tenant", "Starter LLC", "starter");
    }

    @Test
    @DisplayName("Calculate cost for enterprise tenant - should apply 30% discount")
    void calculateCost_EnterpriseTenant_AppliesDiscount() {
        // Given
        when(tenantRepository.findById("enterprise-tenant")).thenReturn(Optional.of(enterpriseTenant));

        // When
        BigDecimal cost = billingService.calculateCost("enterprise-tenant", "api", 1000);

        // Then
        // API base rate: 0.001, Enterprise multiplier: 0.70
        // Expected: 1000 * 0.001 * 0.70 = 0.70
        assertEquals(new BigDecimal("0.7000"), cost);
        verify(tenantRepository).findById("enterprise-tenant");
    }

    @Test
    @DisplayName("Calculate cost for professional tenant - should apply 15% discount")
    void calculateCost_ProfessionalTenant_AppliesDiscount() {
        // Given
        when(tenantRepository.findById("professional-tenant")).thenReturn(Optional.of(professionalTenant));

        // When
        BigDecimal cost = billingService.calculateCost("professional-tenant", "api", 1000);

        // Then
        // API base rate: 0.001, Professional multiplier: 0.85
        // Expected: 1000 * 0.001 * 0.85 = 0.85
        assertEquals(new BigDecimal("0.8500"), cost);
    }

    @Test
    @DisplayName("Calculate cost for starter tenant - should apply no discount")
    void calculateCost_StarterTenant_NoDiscount() {
        // Given
        when(tenantRepository.findById("starter-tenant")).thenReturn(Optional.of(starterTenant));

        // When
        BigDecimal cost = billingService.calculateCost("starter-tenant", "api", 1000);

        // Then
        // API base rate: 0.001, Starter multiplier: 1.00
        // Expected: 1000 * 0.001 * 1.00 = 1.00
        assertEquals(new BigDecimal("1.0000"), cost);
    }

    @Test
    @DisplayName("Calculate cost for storage service")
    void calculateCost_StorageService_CorrectRate() {
        // Given
        when(tenantRepository.findById("enterprise-tenant")).thenReturn(Optional.of(enterpriseTenant));

        // When
        BigDecimal cost = billingService.calculateCost("enterprise-tenant", "storage", 100);

        // Then
        // Storage base rate: 0.05, Enterprise multiplier: 0.70
        // Expected: 100 * 0.05 * 0.70 = 3.50
        assertEquals(new BigDecimal("3.5000"), cost);
    }

    @Test
    @DisplayName("Calculate cost for compute service")
    void calculateCost_ComputeService_CorrectRate() {
        // Given
        when(tenantRepository.findById("enterprise-tenant")).thenReturn(Optional.of(enterpriseTenant));

        // When
        BigDecimal cost = billingService.calculateCost("enterprise-tenant", "compute", 10);

        // Then
        // Compute base rate: 0.10, Enterprise multiplier: 0.70
        // Expected: 10 * 0.10 * 0.70 = 0.70
        assertEquals(new BigDecimal("0.7000"), cost);
    }

    @Test
    @DisplayName("Calculate cost with zero units - should return zero")
    void calculateCost_ZeroUnits_ReturnsZero() {
        // When
        BigDecimal cost = billingService.calculateCost("enterprise-tenant", "api", 0);

        // Then
        assertEquals(BigDecimal.ZERO, cost);
        verify(tenantRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("Calculate cost with null units - should return zero")
    void calculateCost_NullUnits_ReturnsZero() {
        // When
        BigDecimal cost = billingService.calculateCost("enterprise-tenant", "api", null);

        // Then
        assertEquals(BigDecimal.ZERO, cost);
        verify(tenantRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("Calculate cost with unknown tenant - should throw exception")
    void calculateCost_UnknownTenant_ThrowsException() {
        // Given
        when(tenantRepository.findById("unknown-tenant")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            billingService.calculateCost("unknown-tenant", "api", 100);
        });
    }

    @Test
    @DisplayName("Get unit price for enterprise tenant")
    void getUnitPrice_EnterpriseTenant_AppliesDiscount() {
        // Given
        when(tenantRepository.findById("enterprise-tenant")).thenReturn(Optional.of(enterpriseTenant));

        // When
        BigDecimal unitPrice = billingService.getUnitPrice("enterprise-tenant", "api");

        // Then
        // API base rate: 0.001, Enterprise multiplier: 0.70
        // Expected: 0.001 * 0.70 = 0.000700
        assertEquals(new BigDecimal("0.000700"), unitPrice);
    }

    @Test
    @DisplayName("Get unit price with unknown tenant - should default to starter")
    void getUnitPrice_UnknownTenant_DefaultsToStarter() {
        // Given
        when(tenantRepository.findById("unknown-tenant")).thenReturn(Optional.empty());

        // When
        BigDecimal unitPrice = billingService.getUnitPrice("unknown-tenant", "api");

        // Then
        // Should default to starter tier (1.00 multiplier)
        assertEquals(new BigDecimal("0.001000"), unitPrice);
    }

    @Test
    @DisplayName("Get base rate for unknown service - should default to API rate")
    void getBaseRate_UnknownService_ReturnsApiRate() {
        // When
        BigDecimal baseRate = billingService.getBaseRate("unknown-service");

        // Then
        assertEquals(new BigDecimal("0.001"), baseRate);
    }

    @Test
    @DisplayName("Get base rate for null service - should default to API rate")
    void getBaseRate_NullService_ReturnsApiRate() {
        // When
        BigDecimal baseRate = billingService.getBaseRate(null);

        // Then
        assertEquals(new BigDecimal("0.001"), baseRate);
    }
}
