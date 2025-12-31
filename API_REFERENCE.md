# API Reference

Complete API documentation for the Enterprise Consumption Metering Platform.

**Base URL**: `http://localhost:8080/api/v1`

**Content-Type**: `application/json`

**Date Formats**: 
- ISO 8601 DateTime: `2024-01-15T10:30:00Z`
- ISO 8601 Date: `2024-01-15`

---

## Table of Contents

- [Health](#health)
- [Tenants](#tenants)
- [Metering](#metering)
- [Analytics](#analytics)
- [Quota Limits](#quota-limits)
- [Billing Cycles](#billing-cycles)

---

## Health

### GET /health

Check application health status.

**Response 200 OK**

```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:00Z",
  "application": "metering-platform",
  "version": "1.0.0"
}
```

---

## Tenants

### POST /tenants

Create a new tenant.

**Request Body**

```json
{
  "tenantId": "acme-corp",
  "tenantName": "ACME Corporation",
  "tier": "enterprise",
  "status": "active",
  "contactEmail": "billing@acme.com"
}
```

**Response 201 Created**

```json
{
  "tenantId": "acme-corp",
  "tenantName": "ACME Corporation",
  "tier": "enterprise",
  "status": "active",
  "contactEmail": "billing@acme.com",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

**Tiers**: `starter`, `professional`, `enterprise`

**Statuses**: `active`, `suspended`, `trial`

---

### GET /tenants/{tenantId}

Get tenant by ID.

**Response 200 OK**

```json
{
  "tenantId": "acme-corp",
  "tenantName": "ACME Corporation",
  "tier": "enterprise",
  "status": "active",
  "contactEmail": "billing@acme.com",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

**Response 404 Not Found** (if tenant doesn't exist)

---

### PUT /tenants/{tenantId}

Update an existing tenant.

**Request Body**

```json
{
  "tenantName": "ACME Corp Updated",
  "tier": "professional",
  "status": "active",
  "contactEmail": "newemail@acme.com"
}
```

**Response 200 OK** (returns updated tenant)

**Response 404 Not Found** (if tenant doesn't exist)

---

### DELETE /tenants/{tenantId}

Delete a tenant.

**Response 204 No Content**

**Response 404 Not Found** (if tenant doesn't exist)

---

### GET /tenants

List all tenants (paginated).

**Query Parameters**

- `page` (optional, default: 0): Page number (0-indexed)
- `size` (optional, default: 20): Page size
- `sort` (optional): Sort field(s), e.g., `tenantId`, `tenantId,desc`

**Example**: `GET /tenants?page=0&size=20&sort=tenantId`

**Response 200 OK**

```json
{
  "tenants": [
    {
      "tenantId": "acme-corp",
      "tenantName": "ACME Corporation",
      "tier": "enterprise",
      "status": "active",
      "contactEmail": "billing@acme.com",
      "createdAt": "2024-01-15T10:30:00Z",
      "updatedAt": "2024-01-15T10:30:00Z"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0,
  "pageSize": 20
}
```

---

### GET /tenants/status/{status}

Get all tenants with a specific status.

**Path Parameters**

- `status`: `active`, `suspended`, or `trial`

**Response 200 OK** (array of tenants)

---

### GET /tenants/tier/{tier}

Get all tenants with a specific tier.

**Path Parameters**

- `tier`: `starter`, `professional`, or `enterprise`

**Response 200 OK** (array of tenants)

---

### GET /tenants/search

Search tenants by name (case-insensitive partial match).

**Query Parameters**

- `name` (required): Search term

**Example**: `GET /tenants/search?name=acme`

**Response 200 OK** (array of matching tenants)

---

## Metering

### POST /meter

Record a usage event. Checks quota limits before recording.

**Request Body**

```json
{
  "tenantId": "acme-corp",
  "serviceName": "api",
  "unitsConsumed": 150,
  "operation": "data_analysis",
  "userId": "user123"
}
```

**Response 200 OK**

```json
{
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "tenantId": "acme-corp",
  "serviceName": "api",
  "unitsConsumed": 150,
  "unitPrice": 0.000700,
  "costEur": 0.1050,
  "operation": "data_analysis",
  "userId": "user123",
  "eventTimestamp": "2024-01-15T10:30:00Z",
  "status": "success",
  "message": "Usage recorded successfully"
}
```

**Response 403 Forbidden** (if quota exceeded)

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "quota_exceeded",
  "message": "Quota exceeded for tenant: acme-corp. Monthly quota exceeded. Limit: 1000000, Projected: 1000150",
  "status": 403
}
```

**Response 404 Not Found** (if tenant doesn't exist)

**Response 400 Bad Request** (if validation fails)

---

### GET /meter/usage/{tenantId}

Get usage history for a tenant within a date range.

**Path Parameters**

- `tenantId`: Tenant ID

**Query Parameters**

- `start` (optional): Start date/time (ISO 8601). Default: 30 days ago
- `end` (optional): End date/time (ISO 8601). Default: now

**Example**: `GET /meter/usage/acme-corp?start=2024-01-01T00:00:00Z&end=2024-01-31T23:59:59Z`

**Response 200 OK**

```json
[
  {
    "eventId": "123e4567-e89b-12d3-a456-426614174000",
    "tenantId": "acme-corp",
    "serviceName": "api",
    "unitsConsumed": 150,
    "unitPrice": 0.000700,
    "costEur": 0.1050,
    "operation": "data_analysis",
    "userId": "user123",
    "eventTimestamp": "2024-01-15T10:30:00Z"
  }
]
```

**Response 404 Not Found** (if tenant doesn't exist)

---

### GET /meter/usage/{tenantId}/paginated

Get paginated usage history for a tenant.

**Path Parameters**

- `tenantId`: Tenant ID

**Query Parameters**

- `page` (optional, default: 0): Page number
- `size` (optional, default: 20): Page size
- `sort` (optional, default: `eventTimestamp`): Sort field(s)

**Example**: `GET /meter/usage/acme-corp/paginated?page=0&size=20&sort=eventTimestamp,desc`

**Response 200 OK**

```json
{
  "usageEvents": [...],
  "totalElements": 100,
  "totalPages": 5,
  "currentPage": 0,
  "pageSize": 20
}
```

---

### GET /meter/usage/{tenantId}/service/{serviceName}

Get all usage events for a tenant and specific service.

**Path Parameters**

- `tenantId`: Tenant ID
- `serviceName`: Service name

**Example**: `GET /meter/usage/acme-corp/service/api`

**Response 200 OK** (array of usage events)

**Response 404 Not Found** (if tenant doesn't exist)

---

## Analytics

### GET /analytics/invoice/{tenantId}

Generate invoice for a tenant within a date range.

**Path Parameters**

- `tenantId`: Tenant ID

**Query Parameters**

- `start` (optional): Period start date (ISO date). Default: first day of current month
- `end` (optional): Period end date (ISO date). Default: today

**Example**: `GET /analytics/invoice/acme-corp?start=2024-01-01&end=2024-01-31`

**Response 200 OK**

```json
{
  "tenantId": "acme-corp",
  "tenantName": "ACME Corporation",
  "periodStart": "2024-01-01",
  "periodEnd": "2024-01-31",
  "totalUnits": 125000,
  "totalCost": 87.50,
  "eventCount": 248,
  "tier": "enterprise"
}
```

**Response 404 Not Found** (if tenant doesn't exist)

---

### GET /analytics/invoices

Generate invoices for all active tenants within a date range.

**Query Parameters**

- `start` (optional): Period start date (ISO date). Default: first day of current month
- `end` (optional): Period end date (ISO date). Default: today

**Example**: `GET /analytics/invoices?start=2024-01-01&end=2024-01-31`

**Response 200 OK** (array of invoice objects)

---

### GET /analytics/metrics

Get system-wide aggregated metrics.

**Response 200 OK**

```json
{
  "totalEvents": 1247,
  "totalUnits": 456789,
  "totalRevenue": 321.45,
  "activeTenants": 12
}
```

---

### GET /analytics/breakdown/{tenantId}

Get usage breakdown by service for a tenant.

**Path Parameters**

- `tenantId`: Tenant ID

**Query Parameters**

- `start` (optional): Period start date (ISO date). Default: first day of current month
- `end` (optional): Period end date (ISO date). Default: today

**Example**: `GET /analytics/breakdown/acme-corp?start=2024-01-01&end=2024-01-31`

**Response 200 OK**

```json
[
  {
    "service": "api",
    "eventCount": 180,
    "totalUnits": 95000,
    "totalCost": 66.50
  },
  {
    "service": "storage",
    "eventCount": 45,
    "totalUnits": 20000,
    "totalCost": 14.00
  }
]
```

**Response 404 Not Found** (if tenant doesn't exist)

---

## Quota Limits

### POST /quota-limits

Create a new quota limit for a tenant and service.

**Request Body**

```json
{
  "tenantId": "acme-corp",
  "serviceName": "api",
  "monthlyLimit": 1000000,
  "dailyLimit": 50000,
  "warningThreshold": 800000,
  "isActive": true
}
```

**Response 201 Created**

```json
{
  "limitId": "123e4567-e89b-12d3-a456-426614174000",
  "tenantId": "acme-corp",
  "serviceName": "api",
  "monthlyLimit": 1000000,
  "dailyLimit": 50000,
  "warningThreshold": 800000,
  "isActive": true,
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

**Response 404 Not Found** (if tenant doesn't exist)

**Response 409 Conflict** (if quota limit already exists)

---

### GET /quota-limits/{tenantId}/{serviceName}

Get quota limit by tenant ID and service name.

**Response 200 OK** (quota limit object)

**Response 404 Not Found** (if quota limit doesn't exist)

---

### PUT /quota-limits/{tenantId}/{serviceName}

Update an existing quota limit.

**Request Body**

```json
{
  "monthlyLimit": 2000000,
  "dailyLimit": 100000,
  "warningThreshold": 1600000,
  "isActive": true
}
```

**Response 200 OK** (returns updated quota limit)

**Response 404 Not Found** (if quota limit doesn't exist)

---

### DELETE /quota-limits/{tenantId}/{serviceName}

Delete a quota limit.

**Response 204 No Content**

**Response 404 Not Found** (if quota limit doesn't exist)

---

### GET /quota-limits/tenant/{tenantId}

Get all quota limits for a tenant.

**Response 200 OK** (array of quota limit objects)

**Response 404 Not Found** (if tenant doesn't exist)

---

### GET /quota-limits/tenant/{tenantId}/active

Get all active quota limits for a tenant.

**Response 200 OK** (array of active quota limit objects)

**Response 404 Not Found** (if tenant doesn't exist)

---

## Billing Cycles

### POST /billing-cycles

Create a new billing cycle for a tenant.

**Request Body**

```json
{
  "tenantId": "acme-corp",
  "periodStart": "2024-01-01",
  "periodEnd": "2024-01-31",
  "invoiceStatus": "draft",
  "invoiceNumber": "INV-2024-001"
}
```

**Response 201 Created** (billing cycle object)

**Response 404 Not Found** (if tenant doesn't exist)

**Response 409 Conflict** (if billing cycle already exists for this period)

---

### GET /billing-cycles/{cycleId}

Get billing cycle by ID.

**Path Parameters**

- `cycleId`: Billing cycle UUID

**Response 200 OK** (billing cycle object)

**Response 404 Not Found** (if billing cycle doesn't exist)

---

### PUT /billing-cycles/{cycleId}

Update an existing billing cycle.

**Request Body**

```json
{
  "invoiceStatus": "issued",
  "invoiceNumber": "INV-2024-001"
}
```

**Response 200 OK** (returns updated billing cycle)

**Response 404 Not Found** (if billing cycle doesn't exist)

---

### DELETE /billing-cycles/{cycleId}

Delete a billing cycle.

**Response 204 No Content**

**Response 404 Not Found** (if billing cycle doesn't exist)

---

### GET /billing-cycles/tenant/{tenantId}

Get all billing cycles for a tenant.

**Response 200 OK** (array of billing cycle objects)

**Response 404 Not Found** (if tenant doesn't exist)

---

### GET /billing-cycles/tenant/{tenantId}/period

Get billing cycle by tenant and period.

**Query Parameters**

- `periodStart` (required): Period start date (ISO date)
- `periodEnd` (required): Period end date (ISO date)

**Example**: `GET /billing-cycles/tenant/acme-corp/period?periodStart=2024-01-01&periodEnd=2024-01-31`

**Response 200 OK** (billing cycle object)

**Response 404 Not Found** (if billing cycle doesn't exist)

---

### POST /billing-cycles/generate/{tenantId}

Generate a billing cycle by aggregating usage events for a tenant within a period.

**Path Parameters**

- `tenantId`: Tenant ID

**Query Parameters**

- `periodStart` (required): Period start date (ISO date)
- `periodEnd` (required): Period end date (ISO date)

**Example**: `POST /billing-cycles/generate/acme-corp?periodStart=2024-01-01&periodEnd=2024-01-31`

**Response 201 Created** (billing cycle object with aggregated totals)

**Response 404 Not Found** (if tenant doesn't exist)

**Response 409 Conflict** (if billing cycle already exists for this period)

---

## Error Responses

All endpoints may return the following error responses:

### 400 Bad Request

Validation errors or invalid input data.

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "validation_error",
  "message": "Tenant ID is required",
  "status": 400
}
```

### 403 Forbidden

Quota exceeded or access denied.

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "quota_exceeded",
  "message": "Quota exceeded for tenant: acme-corp",
  "status": 403
}
```

### 404 Not Found

Resource not found.

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "tenant_not_found",
  "message": "Tenant not found: acme-corp",
  "status": 404
}
```

### 409 Conflict

Resource already exists (e.g., duplicate tenant ID or quota limit).

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "resource_conflict",
  "message": "Tenant already exists: acme-corp",
  "status": 409
}
```

### 500 Internal Server Error

Unexpected server error.

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "error": "internal_error",
  "message": "An unexpected error occurred",
  "status": 500
}
```

---

## Interactive API Documentation

For interactive API testing and exploration, visit:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

The Swagger UI provides:
- Interactive endpoint testing
- Request/response examples
- Schema definitions
- Authentication testing (when implemented)

---

## Rate Limiting & Quotas

The platform enforces usage quotas at the tenant and service level:

- **Monthly Limits**: Maximum units allowed per month
- **Daily Limits**: Optional maximum units allowed per day
- **Warning Thresholds**: Alert when usage reaches a percentage of the limit (typically 80%)
- **Quota Exceeded**: Requests are rejected with HTTP 403 when limits are exceeded

Quota checking happens automatically when recording usage events via `POST /meter`.

---

## Tiered Pricing

The platform automatically calculates costs based on tenant tiers:

- **Starter**: Full base rate (100%)
- **Professional**: 15% discount (85% of base rate)
- **Enterprise**: 30% discount (70% of base rate)

Base rates by service type:
- **API**: €0.001 per call
- **Storage**: €0.05 per GB
- **Compute**: €0.10 per hour

These rates are applied automatically when recording usage events.

---

## Notes

- All timestamps are in UTC (ISO 8601 format)
- All monetary values are in EUR
- Tenant IDs must be unique and cannot be changed after creation
- Quota limits are enforced in real-time during usage recording
- Billing cycles can be generated automatically from usage events
