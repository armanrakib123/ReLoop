# ReLoop Enterprise System Architecture

## 1. Architectural Pattern: Modular Monolith → Microservices
ReLoop is structured as a **Domain-Driven Modular Monolith** in Spring Boot. Each business domain encapsulates:
- `api/` — REST Controllers, Request/Response DTOs, OpenAPI contracts
- `application/` — Transactional use-case services, state-machine orchestration, event publishers
- `domain/` — Entities, value objects, invariants, repository interfaces
- `infrastructure/` — JPA adapters, external connectors, scheduled/async handlers

Cross-module communication uses explicit service interfaces and Spring Domain Events (backed by an outbox/Kafka pattern in production).

---

## 2. Material Lifecycle State Machine
Every waste batch / listing strictly obeys guarded transitions:

```
CREATED
  │
  ▼ (classify)
CLASSIFIED
  │
  ├──[low-risk & auto-eligible]──────────────────────────┐
  ▼ (request inspection / compliance workflow)           │
VERIFICATION_PENDING ──(reject)──► REJECTED              │
  │                                                      │
  ▼ (lab & quality approval)                             │
VERIFIED ◄───────────────────────────────────────────────┘
  │
  ▼ (publish to marketplace; blocked if approvals pending or hazardous unverified)
PUBLISHED
  │
  ▼ (offer / bid accepted; atomic pessimistic lock prevents double reservation)
NEGOTIATION / RESERVED
  │
  ▼ (digital contract signed)
CONTRACTED
  │
  ▼ (dispatcher assigns vehicle & driver)
PICKUP_SCHEDULED ──► IN_TRANSIT
  │
  ▼ (weighbridge verification at destination)
DELIVERED ──[variance > tolerance]──► DISPUTED
  │
  ▼ (recycling batch intake & output mass balance recorded)
PROCESSED
  │
  ▼ (audit verified & digital passport sealed)
CERTIFIED
```

**Engineering Invariants:**
1. Invalid state transitions throw `InvalidStateTransitionException` (HTTP 409).
2. A listing/lot cannot be reserved simultaneously by two buyers (`@Lock(LockModeType.PESSIMISTIC_WRITE)` + atomic quantity guard).
3. Restricted or hazardous material cannot be published without required workflow approvals (`Safety Officer`, `Environmental Officer`, `Lab/Inspector`).
4. Cancelling a reservation or contract immediately releases held inventory.
5. Every state transition appends an immutable record to `audit_logs` and `material_batch_events`.

---

## 3. Smart Buyer-Seller Matching Engine
Candidates are scored against buyer criteria using configurable weights ($w_i \ge 0, \sum w_i = 1.0$):

$$\text{Score} = \sum_{i=1}^{6} w_i s_i$$

| Factor | Default Weight | Normalization ($s_i \in [0, 100]$) |
|---|---|---|
| Material Compatibility | 0.30 | Exact category/grade match (100), category match (65), compatible secondary (35) |
| Quality Compatibility | 0.25 | Verified lab score & grade alignment |
| Quantity Availability | 0.15 | Ratio of available quantity vs. requested MOQ/target |
| Distance Proximity | 0.10 | Haversine distance decay within `maxDistanceKm` |
| Price Competitiveness | 0.10 | Position relative to buyer's `maxBudgetPerKg` |
| Supplier Reliability | 0.10 | Organization verified status + historical trust score |

---

## 4. Material Batch Genealogy & Digital Passport
- **Many-to-Many Lineage**: `batch_genealogy` links `parent_batch_id` and `child_batch_id` with `consumed_quantity_kg` and `transformation_type` (`SPLIT`, `MERGE`, `RECYCLE`, `REFINE`).
- **Mass Balance Invariant**: For any processing batch, `totalInputKg == recycledOutputKg + secondaryOutputKg + processLossKg` (within rounding tolerance).
- **Digital Material Passport**: Identified by a globally unique `passportCode` (encoded into QR codes), storing immutable provenance, composition, lab results, custody chain, and revocation status.

---

## 5. Double-Entry Financial Accounting Ledger
All financial movements create balanced `journal_entries` containing `journal_lines`:
- $\sum \text{Debit} = \sum \text{Credit}$ enforced before persistence.
- Entries are **append-only** (`immutable`); corrections create explicit `REVERSAL` or `ADJUSTMENT` journal entries.
- Settlements automatically split: Seller Payout, Platform Commission, Logistics Fee, and Applicable Tax/Escrow Release.

---

## 6. Multi-Tenant Security & Segregation of Duties
- **Multi-Organization Membership**: A single user account (`users`) can belong to multiple `organizations` via `organization_memberships`, holding distinct `roles` in each.
- **Tenant Isolation**: Every tenant-owned entity carries `organization_id` (or participant scope `seller_org_id` / `buyer_org_id`). Requests specify active context via JWT + `X-Organization-Id`, verified against active membership.
- **Segregation of Duties**: An inspector who submits a lab/field inspection cannot act as the independent final approver on restricted/hazardous streams.
