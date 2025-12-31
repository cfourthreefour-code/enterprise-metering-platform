package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateQuotaLimitRequest;
import com.meteringplatform1.meteringplatform.dto.response.QuotaLimitResponse;
import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.exception.ValidationException;
import com.meteringplatform1.meteringplatform.repository.QuotaLimitRepository;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuotaLimitService Tests")
class QuotaLimitServiceTest {

    @Mock
    private QuotaLimitRepository quotaLimitRepository;

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private QuotaLimitServiceImpl quotaLimitService;

    private Tenant testTenant;
    private QuotaLimit testQuota;

    @BeforeEach
    void setUp() {
        testTenant = new Tenant("test-tenant", "Test Company", "enterprise");
        testQuota = new QuotaLimit();
        testQuota.setLimitId(UUID.randomUUID());
        testQuota.setTenant(testTenant);
        testQuota.setServiceName("api");
        testQuota.setMonthlyLimit(1000);
        testQuota.setWarningThreshold(800);
        testQuota.setIsActive(true);
    }

    @Test
    @DisplayName("Create quota limit - success - should save and return response")
    void createQuotaLimit_Success_ReturnsResponse() {
        // Given
        CreateQuotaLimitRequest request = new CreateQuotaLimitRequest(
                "test-tenant",
                "api",
                1000,
                null,
                null,
                true
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaLimitRepository.existsByTenantIdAndServiceName("test-tenant", "api")).thenReturn(false);
        when(quotaLimitRepository.save(any(QuotaLimit.class))).thenReturn(testQuota);

        // When
        QuotaLimitResponse response = quotaLimitService.createQuotaLimit(request);

        // Then
        assertNotNull(response);
        assertEquals("api", response.serviceName());
        assertEquals(1000, response.monthlyLimit());
        verify(quotaLimitRepository).save(any(QuotaLimit.class));
    }

    @Test
    @DisplayName("Create quota limit - tenant not found - should throw exception")
    void createQuotaLimit_TenantNotFound_ThrowsException() {
        // Given
        CreateQuotaLimitRequest request = new CreateQuotaLimitRequest(
                "unknown-tenant",
                "api",
                1000,
                null,
                null,
                true
        );
        when(tenantRepository.findById("unknown-tenant")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            quotaLimitService.createQuotaLimit(request);
        });
        verify(quotaLimitRepository, never()).save(any(QuotaLimit.class));
    }

    @Test
    @DisplayName("Create quota limit - already exists - should throw exception")
    void createQuotaLimit_AlreadyExists_ThrowsException() {
        // Given
        CreateQuotaLimitRequest request = new CreateQuotaLimitRequest(
                "test-tenant",
                "api",
                1000,
                null,
                null,
                true
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaLimitRepository.existsByTenantIdAndServiceName("test-tenant", "api")).thenReturn(true);

        // When & Then
        assertThrows(ValidationException.class, () -> {
            quotaLimitService.createQuotaLimit(request);
        });
    }

    @Test
    @DisplayName("Create quota limit - invalid monthly limit - should throw exception")
    void createQuotaLimit_InvalidMonthlyLimit_ThrowsException() {
        // Given
        CreateQuotaLimitRequest request = new CreateQuotaLimitRequest(
                "test-tenant",
                "api",
                0, // Invalid: must be positive
                null,
                null,
                true
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(quotaLimitRepository.existsByTenantIdAndServiceName("test-tenant", "api")).thenReturn(false);

        // When & Then
        assertThrows(ValidationException.class, () -> {
            quotaLimitService.createQuotaLimit(request);
        });
    }

    @Test
    @DisplayName("Get quota limit - success - should return response")
    void getQuotaLimit_Success_ReturnsResponse() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(testQuota));

        // When
        QuotaLimitResponse response = quotaLimitService.getQuotaLimit("test-tenant", "api");

        // Then
        assertNotNull(response);
        assertEquals("api", response.serviceName());
        assertEquals(1000, response.monthlyLimit());
    }

    @Test
    @DisplayName("Get quota limit - not found - should throw exception")
    void getQuotaLimit_NotFound_ThrowsException() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            quotaLimitService.getQuotaLimit("test-tenant", "api");
        });
    }

    @Test
    @DisplayName("Update quota limit - success - should update and return response")
    void updateQuotaLimit_Success_ReturnsUpdatedResponse() {
        // Given
        UpdateQuotaLimitRequest request = new UpdateQuotaLimitRequest(
                2000,
                null,
                null,
                false
        );
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(testQuota));
        when(quotaLimitRepository.save(any(QuotaLimit.class))).thenReturn(testQuota);

        // When
        QuotaLimitResponse response = quotaLimitService.updateQuotaLimit("test-tenant", "api", request);

        // Then
        assertNotNull(response);
        verify(quotaLimitRepository).save(any(QuotaLimit.class));
    }

    @Test
    @DisplayName("Delete quota limit - success - should delete")
    void deleteQuotaLimit_Success_DeletesQuota() {
        // Given
        when(quotaLimitRepository.findByTenantIdAndServiceName("test-tenant", "api"))
                .thenReturn(Optional.of(testQuota));

        // When
        quotaLimitService.deleteQuotaLimit("test-tenant", "api");

        // Then
        verify(quotaLimitRepository).delete(testQuota);
    }

    @Test
    @DisplayName("Get quota limits by tenant - success - should return list")
    void getQuotaLimitsByTenant_Success_ReturnsList() {
        // Given
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);
        when(quotaLimitRepository.findByTenant_TenantId("test-tenant")).thenReturn(List.of(testQuota));

        // When
        List<QuotaLimitResponse> response = quotaLimitService.getQuotaLimitsByTenant("test-tenant");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
    }
}
