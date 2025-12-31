package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for creating a new tenant
 */
public record CreateTenantRequest(
        @NotBlank(message = "Tenant ID is required")
        String tenantId,

        @NotBlank(message = "Tenant name is required")
        String tenantName,

        @NotBlank(message = "Tier is required")
        @Pattern(regexp = "starter|professional|enterprise",
                message = "Tier must be one of: starter, professional, enterprise")
        String tier,

        @Pattern(regexp = "active|suspended|trial",
                message = "Status must be one of: active, suspended, trial")
        String status,

        @Email(message = "Contact email must be a valid email address")
        String contactEmail
) {
    public CreateTenantRequest {
        // Default status to active if not provided
        if (status == null || status.isBlank()) {
            status = "active";
        }
    }
}
