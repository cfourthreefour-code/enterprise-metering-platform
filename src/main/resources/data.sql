-- ============================================================
-- Seed Data for Enterprise Consumption Metering Platform
-- ============================================================

-- Insert demo tenants
INSERT INTO tenants (tenant_id, tenant_name, tier, status, contact_email, created_at, updated_at)
VALUES 
    ('tenant-001', 'Demo Company One', 'professional', 'active', 'contact@demo1.com', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('tenant-002', 'Demo Company Two', 'enterprise', 'active', 'contact@demo2.com', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('acme-corp', 'ACME Corporation', 'enterprise', 'active', 'billing@acme.com', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (tenant_id) DO NOTHING;

-- Insert quota limits for tenant-001
INSERT INTO quota_limits (limit_id, tenant_id, service_name, monthly_limit, daily_limit, warning_threshold, is_active, created_at, updated_at)
VALUES 
    (uuid_generate_v4(), 'tenant-001', 'api', 1000000, 50000, 800000, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (uuid_generate_v4(), 'tenant-001', 'storage', 500000, 25000, 400000, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (uuid_generate_v4(), 'tenant-001', 'compute', 2000000, 100000, 1600000, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (tenant_id, service_name) DO NOTHING;

-- Insert sample usage events for tenant-001 (last 30 days)
INSERT INTO usage_events (event_id, tenant_id, service_name, units_consumed, cost_eur, unit_price, operation, user_id, event_timestamp)
VALUES 
    (uuid_generate_v4(), 'tenant-001', 'api', 1500, 1.0500, 0.000700, 'data_analysis', 'user123', CURRENT_TIMESTAMP - INTERVAL '5 days'),
    (uuid_generate_v4(), 'tenant-001', 'api', 2000, 1.4000, 0.000700, 'data_processing', 'user123', CURRENT_TIMESTAMP - INTERVAL '4 days'),
    (uuid_generate_v4(), 'tenant-001', 'storage', 5000, 0.5000, 0.000100, 'upload', 'user456', CURRENT_TIMESTAMP - INTERVAL '3 days'),
    (uuid_generate_v4(), 'tenant-001', 'compute', 10000, 5.0000, 0.000500, 'batch_job', 'user789', CURRENT_TIMESTAMP - INTERVAL '2 days'),
    (uuid_generate_v4(), 'tenant-001', 'api', 800, 0.5600, 0.000700, 'query', 'user123', CURRENT_TIMESTAMP - INTERVAL '1 day')
ON CONFLICT DO NOTHING;
