package com.meteringplatform1.meteringplatform.dto.mapper;

import com.meteringplatform1.meteringplatform.dto.request.*;
import com.meteringplatform1.meteringplatform.dto.response.*;
import com.meteringplatform1.meteringplatform.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Central mapper class for converting between Entity and DTO objects
 * Provides static methods for all entity conversions
 */
@Component
public class EntityMapper {

    // ============================================================
    // Tenant Mappers
    // ============================================================

    public static Tenant toEntity(CreateTenantRequest request) {
        Tenant tenant = new Tenant();
        tenant.setTenantId(request.tenantId());
        tenant.setTenantName(request.tenantName());
        tenant.setTier(request.tier());
        tenant.setStatus(request.status());
        tenant.setContactEmail(request.contactEmail());
        return tenant;
    }

    public static void updateEntity(UpdateTenantRequest request, Tenant tenant) {
        if (request.tenantName() != null) {
            tenant.setTenantName(request.tenantName());
        }
        if (request.tier() != null) {
            tenant.setTier(request.tier());
        }
        if (request.status() != null) {
            tenant.setStatus(request.status());
        }
        if (request.contactEmail() != null) {
            tenant.setContactEmail(request.contactEmail());
        }
    }

    public static TenantResponse toResponse(Tenant tenant) {
        return new TenantResponse(
                tenant.getTenantId(),
                tenant.getTenantName(),
                tenant.getTier(),
                tenant.getStatus(),
                tenant.getContactEmail(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }

    public static List<TenantResponse> toTenantResponseList(List<Tenant> tenants) {
        return tenants.stream()
                .map(EntityMapper::toResponse)
                .collect(Collectors.toList());
    }

    public static TenantListResponse toTenantListResponse(Page<Tenant> page) {
        return new TenantListResponse(
                toTenantResponseList(page.getContent()),
                (int) page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    // ============================================================
    // UsageEvent Mappers
    // ============================================================

    public static UsageEvent toEntity(CreateUsageEventRequest request, Tenant tenant) {
        UsageEvent event = new UsageEvent();
        event.setTenant(tenant);
        event.setServiceName(request.serviceName());
        event.setUnitsConsumed(request.unitsConsumed());
        event.setOperation(request.operation());
        event.setUserId(request.userId());
        return event;
    }

    public static UsageEventResponse toResponse(UsageEvent event) {
        return new UsageEventResponse(
                event.getEventId(),
                event.getTenant().getTenantId(),
                event.getServiceName(),
                event.getUnitsConsumed(),
                event.getCostEur(),
                event.getUnitPrice(),
                event.getOperation(),
                event.getUserId(),
                event.getEventTimestamp()
        );
    }

    public static List<UsageEventResponse> toUsageEventResponseList(List<UsageEvent> events) {
        return events.stream()
                .map(EntityMapper::toResponse)
                .collect(Collectors.toList());
    }

    public static UsageEventListResponse toUsageEventListResponse(Page<UsageEvent> page) {
        return new UsageEventListResponse(
                toUsageEventResponseList(page.getContent()),
                (int) page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    public static UsageRecordedResponse toRecordedResponse(UsageEvent event, String status, String message) {
        return new UsageRecordedResponse(
                event.getEventId(),
                event.getTenant().getTenantId(),
                event.getUnitsConsumed(),
                event.getCostEur(),
                status,
                message
        );
    }

    // ============================================================
    // QuotaLimit Mappers
    // ============================================================

    public static QuotaLimit toEntity(CreateQuotaLimitRequest request, Tenant tenant) {
        QuotaLimit quota = new QuotaLimit();
        quota.setTenant(tenant);
        quota.setServiceName(request.serviceName());
        quota.setMonthlyLimit(request.monthlyLimit());
        quota.setDailyLimit(request.dailyLimit());
        quota.setWarningThreshold(request.warningThreshold());
        quota.setIsActive(request.isActive());
        return quota;
    }

    public static void updateEntity(UpdateQuotaLimitRequest request, QuotaLimit quota) {
        if (request.monthlyLimit() != null) {
            quota.setMonthlyLimit(request.monthlyLimit());
        }
        if (request.dailyLimit() != null) {
            quota.setDailyLimit(request.dailyLimit());
        }
        if (request.warningThreshold() != null) {
            quota.setWarningThreshold(request.warningThreshold());
        }
        if (request.isActive() != null) {
            quota.setIsActive(request.isActive());
        }
    }

    public static QuotaLimitResponse toResponse(QuotaLimit quota) {
        return new QuotaLimitResponse(
                quota.getLimitId(),
                quota.getTenant().getTenantId(),
                quota.getServiceName(),
                quota.getMonthlyLimit(),
                quota.getDailyLimit(),
                quota.getWarningThreshold(),
                quota.getIsActive(),
                quota.getCreatedAt(),
                quota.getUpdatedAt()
        );
    }

    public static List<QuotaLimitResponse> toQuotaLimitResponseList(List<QuotaLimit> quotas) {
        return quotas.stream()
                .map(EntityMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // BillingCycle Mappers
    // ============================================================

    public static BillingCycle toEntity(CreateBillingCycleRequest request, Tenant tenant) {
        BillingCycle cycle = new BillingCycle();
        cycle.setTenant(tenant);
        cycle.setPeriodStart(request.periodStart());
        cycle.setPeriodEnd(request.periodEnd());
        cycle.setInvoiceStatus(request.invoiceStatus());
        cycle.setInvoiceNumber(request.invoiceNumber());
        return cycle;
    }

    public static void updateEntity(UpdateBillingCycleRequest request, BillingCycle cycle) {
        if (request.periodStart() != null) {
            cycle.setPeriodStart(request.periodStart());
        }
        if (request.periodEnd() != null) {
            cycle.setPeriodEnd(request.periodEnd());
        }
        if (request.totalUnits() != null) {
            cycle.setTotalUnits(request.totalUnits());
        }
        if (request.totalCostEur() != null) {
            cycle.setTotalCostEur(request.totalCostEur());
        }
        if (request.eventCount() != null) {
            cycle.setEventCount(request.eventCount());
        }
        if (request.invoiceStatus() != null) {
            cycle.setInvoiceStatus(request.invoiceStatus());
        }
        if (request.invoiceNumber() != null) {
            cycle.setInvoiceNumber(request.invoiceNumber());
        }
    }

    public static BillingCycleResponse toResponse(BillingCycle cycle) {
        return new BillingCycleResponse(
                cycle.getCycleId(),
                cycle.getTenant().getTenantId(),
                cycle.getPeriodStart(),
                cycle.getPeriodEnd(),
                cycle.getTotalUnits(),
                cycle.getTotalCostEur(),
                cycle.getEventCount(),
                cycle.getInvoiceStatus(),
                cycle.getInvoiceNumber(),
                cycle.getGeneratedAt(),
                cycle.getUpdatedAt()
        );
    }

    public static List<BillingCycleResponse> toBillingCycleResponseList(List<BillingCycle> cycles) {
        return cycles.stream()
                .map(EntityMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // Invoice Mappers (for compatibility with existing InvoiceDTO)
    // ============================================================

    public static InvoiceResponse toInvoiceResponse(com.meteringplatform.model.dto.InvoiceDTO dto) {
        return new InvoiceResponse(
                dto.getTenantId(),
                dto.getTenantName(),
                dto.getPeriodStart(),
                dto.getPeriodEnd(),
                dto.getTotalUnits(),
                dto.getTotalCost(),
                dto.getEventCount(),
                dto.getTier()
        );
    }

    public static List<InvoiceResponse> toInvoiceResponseList(List<com.meteringplatform.model.dto.InvoiceDTO> dtos) {
        return dtos.stream()
                .map(EntityMapper::toInvoiceResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // QuotaStatus Mappers (for compatibility with existing QuotaStatus)
    // ============================================================

    public static QuotaStatusResponse toQuotaStatusResponse(com.meteringplatform.model.dto.QuotaStatus status) {
        // Calculate percentage used since the old QuotaStatus class doesn't have this method
        Double percentageUsed = null;
        if (status.getLimit() != null && status.getLimit() > 0 && status.getCurrentUsage() != null) {
            percentageUsed = (status.getCurrentUsage() * 100.0 / status.getLimit());
        } else {
            percentageUsed = 0.0;
        }
        
        return new QuotaStatusResponse(
                status.getStatus(),
                status.getMessage(),
                status.getCurrentUsage(),
                status.getLimit(),
                percentageUsed
        );
    }
}
