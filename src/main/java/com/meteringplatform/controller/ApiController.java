package com.meteringplatform.controller;

import com.meteringplatform.exception.QuotaExceededException;
import com.meteringplatform.model.dto.MeterRequest;
import com.meteringplatform.model.dto.UsageResponse;
import com.meteringplatform.repository.TenantRepository;
import com.meteringplatform.service.MeteringService;
import com.meteringplatform.service.QuotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// unversioned api for quota and metering
@RestController @RequestMapping("/api")
public class ApiController {

    private final QuotaService quotaService;
    private final MeteringService meteringService;
    private final TenantRepository tenantRepository;

    public ApiController(QuotaService quotaService,
                        MeteringService meteringService,
                        TenantRepository tenantRepository) {
        this.quotaService = quotaService;
        this.meteringService = meteringService;
        this.tenantRepository = tenantRepository;
    }

    @GetMapping("/quota/{tenantId}")
    public ResponseEntity<?> getQuotaStatus(@PathVariable String tenantId) {
        try {
            // return 404 if tenant not found
            if (!tenantRepository.existsById(tenantId)) {
                Map<String, Object> error = new HashMap<>();
                error.put("timestamp", LocalDateTime.now().toString());
                error.put("error", "tenant_not_found");
                error.put("message", "Tenant not found: " + tenantId);
                error.put("status", 404);

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            Map<String, Object> quotaStatus = quotaService.getQuotaStatusForTenant(tenantId);
            return ResponseEntity.ok(quotaStatus);

        } catch (Exception ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now().toString());
            error.put("error", "internal_error");
            error.put("message", "An unexpected error occurred");
            error.put("status", 500);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }


    @PostMapping( "/meter" )
    public ResponseEntity<?> recordUsage(@Valid @RequestBody MeterRequest request) {
        try {
            // validate tenant exists first
            if (!tenantRepository.existsById(request.getTenantId())) {
                Map<String, Object> error = new HashMap<>();
                error.put("timestamp", LocalDateTime.now().toString());
                error.put("error", "tenant_not_found");
                error.put("message", "Tenant not found: " + request.getTenantId());
                error.put("status", 404);
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(error);
            }

            UsageResponse response = meteringService.recordUsage(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch(QuotaExceededException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now().toString());
            error.put("error", "quota_exceeded");
            error.put("message", ex.getMessage());
            error.put("status", 403);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now().toString());
            error.put("error", "internal_error");
            error.put("message", "An unexpected error occurred: " + ex.getMessage());
            error.put("status", 500);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
