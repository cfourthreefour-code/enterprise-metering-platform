package com.meteringplatform1.meteringplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateTenantRequest;
import com.meteringplatform1.meteringplatform.dto.request.UpdateTenantRequest;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.meteringplatform1.metering_platform.MeteringPlatformApplication;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = MeteringPlatformApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("TenantController Integration Tests")
class TenantControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TenantRepository tenantRepository;

    private Tenant testTenant;

    @BeforeEach
    void setUp() {
        tenantRepository.deleteAll();
        testTenant = new Tenant("test-tenant", "Test Company", "enterprise");
        testTenant.setStatus("active");
        testTenant.setContactEmail("test@example.com");
        tenantRepository.save(testTenant);
    }

    @Test
    @DisplayName("POST /api/v1/tenants - Create tenant - should return 201")
    void createTenant_Success_Returns201() throws Exception {
        // Given
        CreateTenantRequest request = new CreateTenantRequest(
                "new-tenant",
                "New Company",
                "professional",
                "active",
                "new@example.com"
        );

        // When & Then
        mockMvc.perform(post("/api/v1/tenants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenantId").value("new-tenant"))
                .andExpect(jsonPath("$.tenantName").value("New Company"))
                .andExpect(jsonPath("$.tier").value("professional"));
    }

    @Test
    @DisplayName("POST /api/v1/tenants - Invalid request - should return 400")
    void createTenant_InvalidRequest_Returns400() throws Exception {
        // Given
        CreateTenantRequest request = new CreateTenantRequest(
                "", // Invalid: empty tenant ID
                "New Company",
                "professional",
                null,
                null
        );

        // When & Then
        mockMvc.perform(post("/api/v1/tenants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/tenants/{tenantId} - Get tenant - should return 200")
    void getTenant_Success_Returns200() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/tenants/{tenantId}", "test-tenant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value("test-tenant"))
                .andExpect(jsonPath("$.tenantName").value("Test Company"))
                .andExpect(jsonPath("$.tier").value("enterprise"));
    }

    @Test
    @DisplayName("GET /api/v1/tenants/{tenantId} - Not found - should return 404")
    void getTenant_NotFound_Returns404() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/tenants/{tenantId}", "unknown-tenant"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/v1/tenants/{tenantId} - Update tenant - should return 200")
    void updateTenant_Success_Returns200() throws Exception {
        // Given
        UpdateTenantRequest request = new UpdateTenantRequest(
                "Updated Company",
                "professional",
                null,
                "updated@example.com"
        );

        // When & Then
        mockMvc.perform(put("/api/v1/tenants/{tenantId}", "test-tenant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantName").value("Updated Company"))
                .andExpect(jsonPath("$.tier").value("professional"));
    }

    @Test
    @DisplayName("DELETE /api/v1/tenants/{tenantId} - Delete tenant - should return 204")
    void deleteTenant_Success_Returns204() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/v1/tenants/{tenantId}", "test-tenant"))
                .andExpect(status().isNoContent());

        // Verify deletion
        assertFalse(tenantRepository.existsByTenantId("test-tenant"));
    }

    @Test
    @DisplayName("GET /api/v1/tenants - List tenants - should return 200")
    void getAllTenants_Success_Returns200() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/tenants")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenants").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/tenants/status/{status} - Get by status - should return 200")
    void getTenantsByStatus_Success_Returns200() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/tenants/status/{status}", "active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("active"));
    }
}
