-- ============================================================
-- Enterprise Consumption Metering Platform - PostgreSQL Schema
-- Generated for JPA Entities with UUID IDs and Instant timestamps
-- ============================================================

-- Enable UUID extension (required for UUID columns)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================
-- Table 1: tenants (Multi-Tenancy Foundation)
-- ============================================================
CREATE TABLE tenants (
    tenant_id VARCHAR(50) PRIMARY KEY,
    tenant_name VARCHAR(100) NOT NULL,
    tier VARCHAR(20) NOT NULL CHECK (tier IN ('starter', 'professional', 'enterprise')),
    status VARCHAR(20) DEFAULT 'active' CHECK (status IN ('active', 'suspended', 'trial')),
    contact_email VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for tenants table
CREATE INDEX idx_tenants_tier ON tenants(tier);
CREATE INDEX idx_tenants_status ON tenants(status);

-- ============================================================
-- Table 2: usage_events (Core Metering Logic)
-- ============================================================
CREATE TABLE usage_events (
    event_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(50) NOT NULL,
    service_name VARCHAR(50) NOT NULL,
    units_consumed INTEGER NOT NULL CHECK (units_consumed > 0),
    cost_eur NUMERIC(10, 4) NOT NULL CHECK (cost_eur >= 0),
    unit_price NUMERIC(10, 6) NOT NULL CHECK (unit_price >= 0),
    operation VARCHAR(100),
    user_id VARCHAR(50),
    event_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usage_event_tenant FOREIGN KEY (tenant_id) 
        REFERENCES tenants(tenant_id) ON DELETE CASCADE
);

-- Indexes for usage_events table
CREATE INDEX idx_usage_tenant_timestamp ON usage_events(tenant_id, event_timestamp);
CREATE INDEX idx_usage_service ON usage_events(service_name);
CREATE INDEX idx_usage_timestamp ON usage_events(event_timestamp);

-- ============================================================
-- Table 3: quota_limits (Rate Limiting)
-- ============================================================
CREATE TABLE quota_limits (
    limit_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(50) NOT NULL,
    service_name VARCHAR(50) NOT NULL,
    monthly_limit INTEGER NOT NULL CHECK (monthly_limit > 0),
    daily_limit INTEGER CHECK (daily_limit IS NULL OR daily_limit > 0),
    warning_threshold INTEGER CHECK (warning_threshold IS NULL OR warning_threshold >= 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quota_limit_tenant FOREIGN KEY (tenant_id) 
        REFERENCES tenants(tenant_id) ON DELETE CASCADE,
    CONSTRAINT uk_quota_tenant_service UNIQUE (tenant_id, service_name)
);

-- Indexes for quota_limits table
CREATE INDEX idx_quota_tenant ON quota_limits(tenant_id);

-- ============================================================
-- Table 4: billing_cycles (Invoice Aggregation)
-- ============================================================
CREATE TABLE billing_cycles (
    cycle_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(50) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    total_units INTEGER NOT NULL DEFAULT 0 CHECK (total_units >= 0),
    total_cost_eur NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (total_cost_eur >= 0),
    event_count INTEGER NOT NULL DEFAULT 0 CHECK (event_count >= 0),
    invoice_status VARCHAR(20) NOT NULL DEFAULT 'draft' 
        CHECK (invoice_status IN ('draft', 'issued', 'paid', 'overdue')),
    invoice_number VARCHAR(50) UNIQUE,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_billing_cycle_tenant FOREIGN KEY (tenant_id) 
        REFERENCES tenants(tenant_id) ON DELETE CASCADE,
    CONSTRAINT uk_billing_tenant_period UNIQUE (tenant_id, period_start, period_end)
);

-- Indexes for billing_cycles table
CREATE INDEX idx_billing_tenant_period ON billing_cycles(tenant_id, period_start);
CREATE INDEX idx_billing_status ON billing_cycles(invoice_status);

-- ============================================================
-- Comments for documentation
-- ============================================================
COMMENT ON TABLE tenants IS 'Multi-tenant isolation foundation - every tenant represents a customer';
COMMENT ON TABLE usage_events IS 'Core metering data - stores individual consumption events with cost calculation';
COMMENT ON TABLE quota_limits IS 'Rate limiting configuration - defines usage quotas per tenant and service';
COMMENT ON TABLE billing_cycles IS 'Invoice aggregation - represents billing periods with invoice status tracking';

COMMENT ON COLUMN usage_events.cost_eur IS 'Cost calculated at event time to lock in price (audit trail)';
COMMENT ON COLUMN usage_events.unit_price IS 'Unit price at time of event (may change over time)';
COMMENT ON COLUMN quota_limits.warning_threshold IS 'Usage level at which to send warning (typically 80% of monthly limit)';
COMMENT ON COLUMN billing_cycles.invoice_status IS 'Status of invoice: draft, issued, paid, or overdue';
