package com.meteringplatform1.meteringplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meteringplatform1.meteringplatform.dto.request.CreateUsageEventRequest;
import com.meteringplatform1.meteringplatform.entity.Tenant;
import com.meteringplatform1.meteringplatform.entity.QuotaLimit;
import com.meteringplatform1.meteringplatform.repository.TenantRepository;
import com.meteringplatform1.meteringplatform.repository.QuotaLimitRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = MeteringPlatformApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("MeteringController Integration Tests")
class MeteringControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private QuotaLimitRepository quotaLimitRepository;

    private Tenant testTenant;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        quotaLimitRepository.deleteAll();
        tenantRepository.deleteAll();
        
        // Create and SAVE tenant first - MUST be persisted before QuotaLimit
        testTenant = new Tenant("test-tenant", "Test Company", "enterprise");
        testTenant.setStatus("active");
        testTenant = tenantRepository.saveAndFlush(testTenant);  // SAVE FIRST with flush

        // Now create QuotaLimit with the SAVED tenant
        QuotaLimit quota = new QuotaLimit();
        quota.setTenant(testTenant);  // Use the persisted tenant
        quota.setServiceName("api");
        quota.setMonthlyLimit(1000000);
        quota.setWarningThreshold(800000);
        quota.setIsActive(true);
        quotaLimitRepository.saveAndFlush(quota);
    }

    @Test
    @DisplayName("POST /api/v1/meter - Record usage - should return 200")
    void recordUsage_Success_Returns200() throws Exception {
        // Given
        CreateUsageEventRequest request = new CreateUsageEventRequest(
                "test-tenant",
                "api",
                100,
                "test_operation",
                "user123"
        );

        // When & Then
        mockMvc.perform(post("/api/v1/meter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.unitsConsumed").value(100))
                .andExpect(jsonPath("$.costEur").exists());
    }

    @Test
    @DisplayName("POST /api/v1/meter - Invalid request - should return 400")
    void recordUsage_InvalidRequest_Returns400() throws Exception {
        // Given
        CreateUsageEventRequest request = new CreateUsageEventRequest(
                "", // Invalid: empty tenant ID
                "api",
                100,
                null,
                null
        );

        // When & Then
        mockMvc.perform(post("/api/v1/meter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/meter - Negative units - should return 400")
    void recordUsage_NegativeUnits_Returns400() throws Exception {
        // Given
        CreateUsageEventRequest request = new CreateUsageEventRequest(
                "test-tenant",
                "api",
                -10, // Invalid: negative units
                null,
                null
        );

        // When & Then
        mockMvc.perform(post("/api/v1/meter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/meter/usage/{tenantId} - Get usage history - should return 200")
    void getUsageHistory_Success_Returns200() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/meter/usage/{tenantId}", "test-tenant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/meter/usage/{tenantId} - Tenant not found - should return 404")
    void getUsageHistory_TenantNotFound_Returns404() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/meter/usage/{tenantId}", "unknown-tenant"))
                .andExpect(status().isNotFound());
    }
}
