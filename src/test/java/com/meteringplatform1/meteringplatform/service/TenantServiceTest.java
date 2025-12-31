package com.meteringplatform1.meteringplatform.service;

import com.meteringplatform1.meteringplatform.dto.request.CreateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.response.TenantResponse;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.exception.ResourceNotFoundException;
import com.meteringplatform1.meteringplatform.exception.ValidationException;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantService Tests")
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private TenantServiceImpl tenantService;

    private Tenant testTenant;

    @BeforeEach
    void setUp() {
        testTenant = new Tenant("test-tenant", "Test Company", "enterprise");
        testTenant.setStatus("active");
        testTenant.setContactEmail("test@example.com");
    }

    @Test
    @DisplayName("Create tenant - should save and return response")
    void createTenant_Success_ReturnsResponse() {
        // Given
        CreateTenantRequest request = new CreateTenantRequest(
                "new-tenant",
                "New Company",
                "professional",
                "active",
                "new@example.com"
        );
        when(tenantRepository.existsByTenantId("new-tenant")).thenReturn(false);
        when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

        // When
        TenantResponse response = tenantService.createTenant(request);

        // Then
        assertNotNull(response);
        assertEquals("test-tenant", response.tenantId());
        verify(tenantRepository).existsByTenantId("new-tenant");
        verify(tenantRepository).save(any(Tenant.class));
    }

    @Test
    @DisplayName("Create tenant with existing ID - should throw exception")
    void createTenant_ExistingId_ThrowsException() {
        // Given
        CreateTenantRequest request = new CreateTenantRequest(
                "existing-tenant",
                "Existing Company",
                "starter",
                null,
                null
        );
        when(tenantRepository.existsByTenantId("existing-tenant")).thenReturn(true);

        // When & Then
        assertThrows(ValidationException.class, () -> {
            tenantService.createTenant(request);
        });
        verify(tenantRepository, never()).save(any(Tenant.class));
    }

    @Test
    @DisplayName("Create tenant with invalid tier - should throw exception")
    void createTenant_InvalidTier_ThrowsException() {
        // Given
        CreateTenantRequest request = new CreateTenantRequest(
                "new-tenant",
                "New Company",
                "invalid-tier",
                null,
                null
        );
        when(tenantRepository.existsByTenantId("new-tenant")).thenReturn(false);

        // When & Then
        assertThrows(ValidationException.class, () -> {
            tenantService.createTenant(request);
        });
    }

    @Test
    @DisplayName("Get tenant by ID - should return response")
    void getTenantById_Success_ReturnsResponse() {
        // Given
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));

        // When
        TenantResponse response = tenantService.getTenantById("test-tenant");

        // Then
        assertNotNull(response);
        assertEquals("test-tenant", response.tenantId());
        assertEquals("Test Company", response.tenantName());
        verify(tenantRepository).findById("test-tenant");
    }

    @Test
    @DisplayName("Get tenant by ID - not found - should throw exception")
    void getTenantById_NotFound_ThrowsException() {
        // Given
        when(tenantRepository.findById("unknown-tenant")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            tenantService.getTenantById("unknown-tenant");
        });
    }

    @Test
    @DisplayName("Update tenant - should update and return response")
    void updateTenant_Success_ReturnsUpdatedResponse() {
        // Given
        UpdateTenantRequest request = new UpdateTenantRequest(
                "Updated Company",
                "professional",
                "suspended",
                "updated@example.com"
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

        // When
        TenantResponse response = tenantService.updateTenant("test-tenant", request);

        // Then
        assertNotNull(response);
        ArgumentCaptor<Tenant> captor = ArgumentCaptor.forClass(Tenant.class);
        verify(tenantRepository).save(captor.capture());
        Tenant saved = captor.getValue();
        assertEquals("Updated Company", saved.getTenantName());
        assertEquals("professional", saved.getTier());
        assertEquals("suspended", saved.getStatus());
    }

    @Test
    @DisplayName("Update tenant - partial update - should only update provided fields")
    void updateTenant_PartialUpdate_UpdatesOnlyProvidedFields() {
        // Given
        UpdateTenantRequest request = new UpdateTenantRequest(
                "Updated Company",
                null,
                null,
                null
        );
        when(tenantRepository.findById("test-tenant")).thenReturn(Optional.of(testTenant));
        when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

        // When
        tenantService.updateTenant("test-tenant", request);

        // Then
        ArgumentCaptor<Tenant> captor = ArgumentCaptor.forClass(Tenant.class);
        verify(tenantRepository).save(captor.capture());
        Tenant saved = captor.getValue();
        assertEquals("Updated Company", saved.getTenantName());
        assertEquals("enterprise", saved.getTier()); // Should remain unchanged
    }

    @Test
    @DisplayName("Delete tenant - should delete successfully")
    void deleteTenant_Success_DeletesTenant() {
        // Given
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);

        // When
        tenantService.deleteTenant("test-tenant");

        // Then
        verify(tenantRepository).deleteById("test-tenant");
    }

    @Test
    @DisplayName("Delete tenant - not found - should throw exception")
    void deleteTenant_NotFound_ThrowsException() {
        // Given
        when(tenantRepository.existsByTenantId("unknown-tenant")).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            tenantService.deleteTenant("unknown-tenant");
        });
        verify(tenantRepository, never()).deleteById(anyString());
    }

    @Test
    @DisplayName("Get all tenants - should return paginated response")
    void getAllTenants_Success_ReturnsPaginatedResponse() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Tenant> page = new PageImpl<>(List.of(testTenant), pageable, 1);
        when(tenantRepository.findAll(pageable)).thenReturn(page);

        // When
        var response = tenantService.getAllTenants(pageable);

        // Then
        assertNotNull(response);
        assertEquals(1, response.tenants().size());
        assertEquals(1, response.totalElements());
        verify(tenantRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Get tenants by status - should return filtered list")
    void getTenantsByStatus_Success_ReturnsFilteredList() {
        // Given
        when(tenantRepository.findByStatus("active")).thenReturn(List.of(testTenant));

        // When
        List<TenantResponse> response = tenantService.getTenantsByStatus("active");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(tenantRepository).findByStatus("active");
    }

    @Test
    @DisplayName("Get tenants by tier - should return filtered list")
    void getTenantsByTier_Success_ReturnsFilteredList() {
        // Given
        when(tenantRepository.findByTier("enterprise")).thenReturn(List.of(testTenant));

        // When
        List<TenantResponse> response = tenantService.getTenantsByTier("enterprise");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(tenantRepository).findByTier("enterprise");
    }

    @Test
    @DisplayName("Search tenants by name - should return matching tenants")
    void searchTenantsByName_Success_ReturnsMatchingTenants() {
        // Given
        when(tenantRepository.searchByTenantName("Test")).thenReturn(List.of(testTenant));

        // When
        List<TenantResponse> response = tenantService.searchTenantsByName("Test");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(tenantRepository).searchByTenantName("Test");
    }

    @Test
    @DisplayName("Tenant exists - should return true")
    void tenantExists_Exists_ReturnsTrue() {
        // Given
        when(tenantRepository.existsByTenantId("test-tenant")).thenReturn(true);

        // When
        boolean exists = tenantService.tenantExists("test-tenant");

        // Then
        assertTrue(exists);
        verify(tenantRepository).existsByTenantId("test-tenant");
    }
}
