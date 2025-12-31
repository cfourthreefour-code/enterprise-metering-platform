package com.meteringplatform1.meteringplatform.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for updating an existing tenant
 * All fields are optional - only provided fields will be updated
 */
public record UpdateTenantRequest(
        String tenantName,

        @Pattern(regexp = "starter|professional|enterprise",
                message = "Tier must be one of: starter, professional, enterprise")
        String tier,

        @Pattern(regexp = "active|suspended|trial",
                message = "Status must be one of: active, suspended, trial")
        String status,

        @Email(message = "Contact email must be a valid email address")
        String contactEmail
) {
}
