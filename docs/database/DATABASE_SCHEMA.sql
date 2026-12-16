-- =============================================================================
-- ReLoop — Industrial Circular Economy & Waste Exchange Ecosystem
-- Production PostgreSQL + PostGIS Schema Blueprint
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- CREATE EXTENSION IF NOT EXISTS postgis; -- Enable in spatial production DB

-- 1. IDENTITY & MULTI-ORGANIZATION
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(50),
    full_name VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(60) NOT NULL, -- WASTE_GENERATOR, BUYER_RECYCLER, LOGISTICS, VERIFICATION_COMPLIANCE, FINANCIAL_COMMERCIAL, PLATFORM_COMMUNITY
    registration_number VARCHAR(120),
    country_code VARCHAR(10) NOT NULL DEFAULT 'BD',
    city VARCHAR(120),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    verification_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    trust_score NUMERIC(5,2) NOT NULL DEFAULT 75.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organization_memberships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    role_code VARCHAR(80) NOT NULL,
    department VARCHAR(120),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, organization_id, role_code)
);

-- 2. WASTE & MATERIAL LIFECYCLE
CREATE TABLE waste_listings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    listing_code VARCHAR(64) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    material_category VARCHAR(80) NOT NULL,
    material_grade VARCHAR(80),
    hazard_level VARCHAR(30) NOT NULL DEFAULT 'LOW',
    total_quantity_kg NUMERIC(14,3) NOT NULL,
    available_quantity_kg NUMERIC(14,3) NOT NULL,
    reserved_quantity_kg NUMERIC(14,3) NOT NULL DEFAULT 0,
    expected_price_per_kg NUMERIC(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'BDT',
    lifecycle_state VARCHAR(40) NOT NULL,
    city VARCHAR(120),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    version BIGINT NOT NULL DEFAULT 0,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE material_batch_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL,
    batch_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    previous_state VARCHAR(50),
    new_state VARCHAR(50),
    actor_id UUID NOT NULL,
    event_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reason TEXT,
    metadata JSONB
);
CREATE INDEX idx_batch_events_history ON material_batch_events (tenant_id, batch_id, event_time);

-- 3. QUALITY, APPROVAL WORKFLOWS & MARKETPLACE
CREATE TABLE inspections (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    listing_id UUID NOT NULL REFERENCES waste_listings(id),
    inspector_id UUID NOT NULL REFERENCES users(id),
    approver_id UUID REFERENCES users(id),
    contamination_pct NUMERIC(5,2),
    moisture_pct NUMERIC(5,2),
    assigned_grade VARCHAR(60),
    status VARCHAR(40) NOT NULL,
    lab_report_ref VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE marketplace_offers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    listing_id UUID NOT NULL REFERENCES waste_listings(id),
    buyer_org_id UUID NOT NULL REFERENCES organizations(id),
    buyer_user_id UUID NOT NULL REFERENCES users(id),
    offer_type VARCHAR(30) NOT NULL, -- FIXED, BID, COUNTER, SEALED_BID
    quantity_kg NUMERIC(14,3) NOT NULL,
    price_per_kg NUMERIC(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. CONTRACTS, LOGISTICS, WEIGHBRIDGE & DISPUTES
CREATE TABLE contracts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    contract_number VARCHAR(64) NOT NULL UNIQUE,
    listing_id UUID NOT NULL REFERENCES waste_listings(id),
    seller_org_id UUID NOT NULL REFERENCES organizations(id),
    buyer_org_id UUID NOT NULL REFERENCES organizations(id),
    agreed_quantity_kg NUMERIC(14,3) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    total_value NUMERIC(16,2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE shipments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    contract_id UUID NOT NULL REFERENCES contracts(id),
    logistics_org_id UUID REFERENCES organizations(id),
    vehicle_plate VARCHAR(50),
    driver_name VARCHAR(120),
    origin_weight_kg NUMERIC(14,3),
    destination_weight_kg NUMERIC(14,3),
    discrepancy_kg NUMERIC(14,3),
    status VARCHAR(40) NOT NULL,
    dispatched_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ
);

-- 5. RECYCLING GENEALOGY & DIGITAL MATERIAL PASSPORT
CREATE TABLE processing_batches (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    recycler_org_id UUID NOT NULL REFERENCES organizations(id),
    batch_code VARCHAR(64) NOT NULL UNIQUE,
    input_quantity_kg NUMERIC(14,3) NOT NULL,
    recycled_output_kg NUMERIC(14,3) NOT NULL,
    secondary_output_kg NUMERIC(14,3) NOT NULL DEFAULT 0,
    process_loss_kg NUMERIC(14,3) NOT NULL DEFAULT 0,
    yield_pct NUMERIC(5,2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE batch_genealogy (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    parent_batch_id UUID NOT NULL,
    child_batch_id UUID NOT NULL,
    consumed_quantity_kg NUMERIC(14,3) NOT NULL,
    transformation_type VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE material_passports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    passport_code VARCHAR(80) NOT NULL UNIQUE,
    batch_id UUID NOT NULL,
    issuer_org_id UUID NOT NULL REFERENCES organizations(id),
    material_summary TEXT NOT NULL,
    carbon_avoided_kg NUMERIC(14,3) NOT NULL DEFAULT 0,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. DOUBLE-ENTRY APPEND-ONLY FINANCIAL LEDGER
CREATE TABLE accounts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID REFERENCES organizations(id),
    account_code VARCHAR(64) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    account_type VARCHAR(30) NOT NULL -- ASSET, LIABILITY, REVENUE, EXPENSE, ESCROW
);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    reference_id VARCHAR(120) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    reversal_of_id UUID REFERENCES journal_entries(id),
    posted_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE journal_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    journal_entry_id UUID NOT NULL REFERENCES journal_entries(id),
    account_id UUID NOT NULL REFERENCES accounts(id),
    debit NUMERIC(16,2) NOT NULL DEFAULT 0,
    credit NUMERIC(16,2) NOT NULL DEFAULT 0
);

-- 7. IMMUTABLE AUDIT LOGS
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID,
    actor_user_id UUID NOT NULL,
    action VARCHAR(120) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(120) NOT NULL,
    details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
