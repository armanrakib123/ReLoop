# ReLoop — Global Industrial Circular Economy & Waste Exchange Ecosystem

**ReLoop** is an enterprise-grade, multi-tenant, API-first, offline-capable **Industrial Resource Intelligence & Circular Economy Operating Platform** built with **Java (Spring Boot)**, **Next.js (TypeScript)**, and **PostgreSQL/PostGIS + Kafka + Redis**.

> *One factory's industrial waste is another manufacturer's raw material.*

---

## Core Architecture

ReLoop follows a **Modular Monolith** architecture designed for clean domain boundaries (`api`, `application`, `domain`, `infrastructure`) so domains can scale independently into microservices as traffic grows:

1. **Identity, Multi-Tenancy & RBAC/ABAC (`identity`, `organization`)**
   - Single user identity across multiple organizations and multiple roles (60+ industrial roles grouped into 6 organization ecosystems: Waste Generator, Buyer/Recycler, Logistics, Verification & Compliance, Financial & Commercial, Platform & Community).
   - Tenant-isolated active organization context switching (`X-Organization-Id` / JWT claims).
2. **Industrial Waste & Material Classification (`waste`, `material`)**
   - Recurring & batch waste registration, QR identifiers, hazard & contamination risk classification, AI-assisted suggestion with mandatory human verification gates for hazardous/restricted streams.
   - **Guarded Material Lifecycle State Machine**: `CREATED → CLASSIFIED → VERIFICATION_PENDING → VERIFIED → PUBLISHED → NEGOTIATION → CONTRACTED → PICKUP_SCHEDULED → IN_TRANSIT → DELIVERED → PROCESSED → CERTIFIED` (plus `DISPUTED`, `COMPLIANCE_HOLD`, `CANCELLED`, `REJECTED`).
3. **Industrial Marketplace, Bidding & Smart Matching (`marketplace`, `matching`)**
   - Fixed-price listings, buyer offers, counter-offers, sealed bids, reverse/forward auctions.
   - **Weighted Smart Buyer-Seller Matching Engine** ($Score = \sum_{i=1}^6 w_i s_i$) scoring material compatibility (30%), quality (25%), quantity (15%), distance (10%), price competitiveness (10%), and supplier reliability (10%).
4. **Quality Inspection & Laboratory Management (`quality`)**
   - Sample collection, test parameter validation, contamination reporting, independent verifier segregation-of-duties (an inspector cannot final-approve restricted reports requiring independent review).
5. **Conditional Multi-Level Approval Workflow Engine (`workflow`)**
   - Rule-based dynamic approval chains (e.g., Waste Manager → Safety Officer → Environmental Officer → Factory Manager → Independent Lab) with SLA deadlines, escalation, delegation, and audit history.
6. **Contracts, Logistics, Inventory & Weighbridge (`contract`, `logistics`, `inventory`, `weighbridge`)**
   - Digital contracts, driver/vehicle assignment, GPS checkpoint tracking, proof of pickup & delivery, stock lot reservation with pessimistic/optimistic locking to prevent overselling.
   - **Weighbridge Discrepancy Detection**: automatic weight-slip comparison between origin and destination, automatically raising a `WEIGHT_DISPUTE` if variance exceeds tolerance.
7. **Recycling Mass-Balance & Digital Material Passport (`recycling`, `digitalpassport`)**
   - Parent-child **Batch Genealogy Graph** supporting 1-to-many splits and many-to-1 merges.
   - Mass-balance tracking (`input = recycled_output + recoverable_secondary + process_loss`).
   - Tamper-evident **Digital Material Passport** with public QR verification and revocation support.
8. **Double-Entry Financial Ledger & Settlement (`finance`)**
   - Append-only double-entry accounting (`Debit == Credit`), escrow hold/release, platform commission, transport charges, and reversal-only corrections (no in-place mutation or deletion).
9. **Compliance, Carbon Analytics & Digital Twin (`compliance`, `sustainability`, `digitaltwin`)**
   - Jurisdiction permits, Basel Convention export checks, incident & safety reporting.
   - Methodology-versioned Carbon Impact Engine (distinguishing avoided emissions vs. direct transport/processing emissions).
   - **Digital Twin Resource Simulator** for what-if plant capacity, energy, manpower, yield, and cost modeling.
10. **Offline-First Field Sync & IoT Telemetry (`offline`, `iot`, `audit`)**
    - Idempotent batch synchronization (`operationId` deduplication, conflict detection for inspections/inventory/deliveries).
    - IoT device registry & threshold alerting (weight, temperature, humidity, energy).
    - Immutable audit trail for every state transition and administrative action.

---

## Project Structure

```text
├── backend/                   # Java + Spring Boot Modular Monolith
│   ├── src/main/java/com/reloop/
│   │   ├── common/            # Shared exceptions, security context, auditing, pagination
│   │   ├── identity/          # Users, JWT auth, RBAC/ABAC, 60+ roles, org switching
│   │   ├── organization/      # Multi-tenant orgs, branches, verification, trust scores
│   │   ├── waste/             # Waste listings, lifecycle state machine, batches
│   │   ├── marketplace/       # Search, offers, bids, negotiations, smart matching
│   │   ├── quality/           # Inspections, lab samples, test results, segregation rules
│   │   ├── workflow/          # Multi-level conditional approval engine
│   │   ├── contract/          # Purchase orders, digital contracts, reservations
│   │   ├── logistics/         # Shipments, vehicles, drivers, weighbridge discrepancy
│   │   ├── inventory/         # Warehouses, stock lots, reservations
│   │   ├── recycling/         # Processing batches, mass-balance, genealogy graph
│   │   ├── digitalpassport/   # QR Material Passports & public verification
│   │   ├── finance/           # Append-only double-entry ledger, invoices, settlements
│   │   ├── compliance/        # Permits, incidents, disputes
│   │   ├── sustainability/    # Carbon footprint & circularity KPIs
│   │   ├── digitaltwin/       # Mathematical plant capacity & yield simulator
│   │   ├── iot/               # Device registry & sensor telemetry ingestion
│   │   ├── offline/           # Idempotent field sync & conflict resolution
│   │   └── analytics/         # Role-based KPIs & executive dashboards
│   └── src/test/              # Unit & Integration tests (Isolation, Concurrency, Ledger)
├── frontend/                  # Next.js + React + TypeScript Multi-Role Enterprise Portal
├── infrastructure/            # Docker Compose (Postgres+PostGIS, Kafka, Redis, EMQX, Grafana)
└── docs/                      # Architecture, PostgreSQL DDL, API & Security docs
```

---

## Quick Start

### 1. Run Backend (Java + Spring Boot)
```bash
cd backend
./mvnw spring-boot:run
```
- API Base URL: `http://localhost:8080`
- Swagger / OpenAPI UI: `http://localhost:8080/swagger-ui.html`
- Default dev profile uses zero-dependency embedded H2 (PostgreSQL mode) with automatic realistic seed data (Bangladesh Textile Factory, Polymer Recycler, Logistics Fleet, Testing Lab, Regulator, and Bank).
- Production profile (`--spring.profiles.active=prod`) connects to **PostgreSQL + PostGIS**, **Redis**, and **Apache Kafka** via `infrastructure/docker-compose.yml`.

### 2. Run Frontend (Next.js Enterprise Portal)
```bash
cd frontend
npm install
npm run dev
```
- Web Portal URL: `http://localhost:3000`
