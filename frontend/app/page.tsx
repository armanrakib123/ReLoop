"use client";

import React, { useEffect, useState } from "react";
import {
  Activity,
  Award,
  Building2,
  CheckCircle2,
  Cpu,
  Factory,
  FileCheck2,
  FlaskConical,
  Globe2,
  Landmark,
  Layers,
  Leaf,
  LogOut,
  PackageCheck,
  QrCode,
  Recycle,
  RefreshCw,
  Scale,
  ShieldAlert,
  ShieldCheck,
  Sparkles,
  Truck,
  Users,
  WifiOff,
} from "lucide-react";
import { apiFetch, AuthSession } from "@/lib/api";

type TabKey =
  | "overview"
  | "waste"
  | "approvals"
  | "marketplace"
  | "logistics"
  | "recycling"
  | "passports"
  | "finance"
  | "compliance"
  | "ecosystem";

const DEMO_PERSONAS = [
  {
    label: "Tariqur Rahman (Multi-Org: Factory + Recycler)",
    email: "rahman@dhakaknit.bd",
    password: "Password123!",
    tag: "WASTE_GENERATOR + BUYER_RECYCLER",
  },
  {
    label: "Nusrat Jahan (Buyer & Recycling Plant)",
    email: "buyer@ecopoly.bd",
    password: "Password123!",
    tag: "BUYER_RECYCLER",
  },
  {
    label: "Dr. Kamal Hossain (Independent Lab & QC)",
    email: "inspector@sgslab.bd",
    password: "Password123!",
    tag: "VERIFICATION_COMPLIANCE",
  },
  {
    label: "Mahmudul Hasan (Logistics & Weighbridge)",
    email: "dispatch@greenhaul.bd",
    password: "Password123!",
    tag: "LOGISTICS",
  },
  {
    label: "Sajid Karim (Trade Finance & Ledger)",
    email: "finance@bracbank.bd",
    password: "Password123!",
    tag: "FINANCIAL_COMMERCIAL",
  },
  {
    label: "Platform Super Admin (Global Ops)",
    email: "admin@reloop.io",
    password: "Password123!",
    tag: "PLATFORM_ADMIN",
  },
];

const TABS: { key: TabKey; label: string; icon: React.ReactNode }[] = [
  { key: "overview", label: "Executive KPIs", icon: <Activity size={15} /> },
  { key: "waste", label: "Waste & Lifecycle", icon: <Factory size={15} /> },
  { key: "approvals", label: "Approvals & Lab", icon: <FlaskConical size={15} /> },
  { key: "marketplace", label: "Marketplace & AI Match", icon: <Sparkles size={15} /> },
  { key: "logistics", label: "Contracts & Weighbridge", icon: <Truck size={15} /> },
  { key: "recycling", label: "Recycling & Digital Twin", icon: <Recycle size={15} /> },
  { key: "passports", label: "Digital Passports", icon: <QrCode size={15} /> },
  { key: "finance", label: "Double-Entry Ledger", icon: <Landmark size={15} /> },
  { key: "compliance", label: "Compliance, IoT & Sync", icon: <Cpu size={15} /> },
  { key: "ecosystem", label: "Orgs & 60+ Roles", icon: <Users size={15} /> },
];

export default function ReLoopPortal() {
  const [session, setSession] = useState<AuthSession | null>(null);
  const [email, setEmail] = useState("rahman@dhakaknit.bd");
  const [password, setPassword] = useState("Password123!");
  const [tab, setTab] = useState<TabKey>("overview");
  const [toast, setToast] = useState<{ type: "ok" | "err"; msg: string } | null>(null);
  const [loading, setLoading] = useState(false);

  // Domain Data States
  const [dashboard, setDashboard] = useState<any>(null);
  const [myWaste, setMyWaste] = useState<any[]>([]);
  const [marketplace, setMarketplace] = useState<any[]>([]);
  const [matches, setMatches] = useState<any[]>([]);
  const [workflows, setWorkflows] = useState<any[]>([]);
  const [inspections, setInspections] = useState<any[]>([]);
  const [offersByListing, setOffersByListing] = useState<Record<string, any[]>>({});
  const [contracts, setContracts] = useState<any[]>([]);
  const [shipments, setShipments] = useState<any[]>([]);
  const [batches, setBatches] = useState<any[]>([]);
  const [passports, setPassports] = useState<any[]>([]);
  const [verifiedPassport, setVerifiedPassport] = useState<any>(null);
  const [passportQuery, setPassportQuery] = useState("DPP-BD-TEX-2026");
  const [ledger, setLedger] = useState<any[]>([]);
  const [permits, setPermits] = useState<any[]>([]);
  const [disputes, setDisputes] = useState<any[]>([]);
  const [iotDevices, setIotDevices] = useState<any[]>([]);
  const [iotReadings, setIotReadings] = useState<any[]>([]);
  const [syncHistory, setSyncHistory] = useState<any[]>([]);
  const [orgs, setOrgs] = useState<any[]>([]);
  const [roles, setRoles] = useState<any[]>([]);
  const [auditLogs, setAuditLogs] = useState<any[]>([]);

  // Form States
  const [newWaste, setNewWaste] = useState({
    title: "100% Organic Cotton Fleece Cuttings",
    description: "Sorted baled pre-consumer fleece scraps",
    materialCategory: "TEXTILE_SCRAP",
    materialGrade: "GRADE_A",
    hazardLevel: "LOW",
    totalQuantityKg: 6000,
    expectedPricePerKg: 72,
    city: "Dhaka",
  });
  const [matchForm, setMatchForm] = useState({
    desiredCategory: "TEXTILE_SCRAP",
    preferredGrade: "GRADE_A",
    requiredQuantityKg: 8000,
    maxPricePerKg: 78,
    maxDistanceKm: 250,
  });
  const [twinForm, setTwinForm] = useState({
    materialCategory: "PLASTIC_HDPE",
    plannedMonthlyInputTons: 22,
    plantDailyCapacityTons: 1.0,
    electricityCostPerKwh: 9.5,
    targetSellingPricePerKg: 112,
  });
  const [twinResult, setTwinResult] = useState<any>(null);
  const [telemetryForm, setTelemetryForm] = useState({
    deviceCode: "IOT-TH-GAZIPUR-02",
    metricName: "ambient_temp_c",
    metricValue: 48.5,
    unit: "C",
  });

  const notify = (type: "ok" | "err", msg: string) => {
    setToast({ type, msg });
    setTimeout(() => setToast(null), 5000);
  };

  const handleLogin = async (loginEmail: string, loginPass: string) => {
    try {
      setLoading(true);
      const auth = await apiFetch<AuthSession>("/auth/login", {
        method: "POST",
        body: JSON.stringify({ email: loginEmail, password: loginPass }),
      });
      setSession(auth);
      notify("ok", `Signed in as ${auth.fullName}`);
    } catch (e: any) {
      notify("err", e.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSwitchOrg = async (orgId: string) => {
    if (!session) return;
    try {
      const updated = await apiFetch<AuthSession>(
        "/auth/switch-organization",
        { method: "POST", body: JSON.stringify({ organizationId: orgId }) },
        session.accessToken
      );
      setSession(updated);
      notify("ok", "Switched active organization context");
    } catch (e: any) {
      notify("err", e.message);
    }
  };

  const refreshAll = async () => {
    if (!session) return;
    const t = session.accessToken;
    const o = session.activeOrganizationId;
    try {
      const [
        dashData,
        mktData,
        wfData,
        inspData,
        cntData,
        shpData,
        batData,
        ppData,
        ledData,
        dispData,
        devData,
        readData,
        orgData,
        roleData,
        audData,
      ] = await Promise.all([
        apiFetch<any>("/analytics/dashboard", {}, t, o),
        apiFetch<any[]>("/marketplace/listings", {}, t, o),
        apiFetch<any[]>("/workflows", {}, t, o),
        apiFetch<any[]>("/inspections", {}, t, o),
        apiFetch<any[]>("/contracts", {}, t, o),
        apiFetch<any[]>("/shipments", {}, t, o),
        apiFetch<any[]>("/recycling/batches", {}, t, o),
        apiFetch<any[]>("/passports", {}, t, o),
        apiFetch<any[]>("/finance/ledger", {}, t, o),
        apiFetch<any[]>("/disputes", {}, t, o),
        apiFetch<any[]>("/iot/devices", {}, t, o),
        apiFetch<any[]>("/iot/telemetry", {}, t, o),
        apiFetch<any[]>("/organizations", {}, t, o),
        apiFetch<any[]>("/identity/roles", {}, t, o),
        apiFetch<any[]>("/audit/logs", {}, t, o),
      ]);
      setDashboard(dashData);
      setMarketplace(mktData);
      setWorkflows(wfData);
      setInspections(inspData);
      setContracts(cntData);
      setShipments(shpData);
      setBatches(batData);
      setPassports(ppData);
      setLedger(ledData);
      setDisputes(dispData);
      setIotDevices(devData);
      setIotReadings(readData);
      setOrgs(orgData);
      setRoles(roleData);
      setAuditLogs(audData);

      if (o) {
        const [wasteData, permData, syncData] = await Promise.all([
          apiFetch<any[]>("/waste/listings", {}, t, o),
          apiFetch<any[]>("/compliance/permits", {}, t, o),
          apiFetch<any[]>("/sync/history", {}, t, o),
        ]);
        setMyWaste(wasteData);
        setPermits(permData);
        setSyncHistory(syncData);
      }

      // Load offers for marketplace listings
      const offerMap: Record<string, any[]> = {};
      await Promise.all(
        mktData.slice(0, 6).map(async (l) => {
          offerMap[l.id] = await apiFetch<any[]>(`/marketplace/listings/${l.id}/offers`, {}, t, o);
        })
      );
      setOffersByListing(offerMap);
    } catch (e: any) {
      notify("err", e.message);
    }
  };

  useEffect(() => {
    if (session) {
      refreshAll();
    }
  }, [session?.accessToken, session?.activeOrganizationId]);

  const activeOrg = session?.memberships.find((m) => m.organizationId === session.activeOrganizationId);

  if (!session) {
    return (
      <div style={{ maxWidth: 1080, margin: "0 auto", padding: "48px 20px" }}>
        <div style={{ display: "flex", alignItems: "center", gap: 12, marginBottom: 14 }}>
          <div
            style={{
              width: 44,
              height: 44,
              borderRadius: 12,
              background: "linear-gradient(135deg, #10b981, #06b6d4)",
              display: "grid",
              placeItems: "center",
              color: "#032016",
              fontWeight: 800,
            }}
          >
            <Recycle size={24} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: 28, letterSpacing: "-0.02em" }}>
              ReLoop <span style={{ color: "#10b981" }}>Circular Economy OS</span>
            </h1>
            <p style={{ margin: 0, color: "var(--muted)", fontSize: 14 }}>
              Enterprise Multi-Tenant Waste-to-Resource Exchange, Material Traceability &amp; Digital Twin Platform
            </p>
          </div>
        </div>

        {toast && (
          <div
            className="card"
            style={{
              marginBottom: 18,
              borderColor: toast.type === "err" ? "var(--rose)" : "var(--emerald)",
              color: toast.type === "err" ? "#fda4af" : "#6ee7b7",
            }}
          >
            {toast.msg}
          </div>
        )}

        <div style={{ display: "grid", gridTemplateColumns: "1fr 1.35fr", gap: 20, marginTop: 26 }}>
          <div className="card">
            <h2 style={{ marginTop: 0, fontSize: 18 }}>Enterprise Sign In</h2>
            <p style={{ color: "var(--muted)", fontSize: 13 }}>
              Single identity across multiple industrial organizations and 60+ ecosystem roles.
            </p>
            <div style={{ display: "grid", gap: 12, marginTop: 16 }}>
              <div>
                <label style={{ fontSize: 12, color: "var(--muted)" }}>Work Email</label>
                <input className="input" value={email} onChange={(e) => setEmail(e.target.value)} />
              </div>
              <div>
                <label style={{ fontSize: 12, color: "var(--muted)" }}>Password</label>
                <input
                  className="input"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
              </div>
              <button
                className="btn btn-primary"
                style={{ justifyContent: "center", padding: "11px 16px" }}
                disabled={loading}
                onClick={() => handleLogin(email, password)}
              >
                {loading ? "Signing in..." : "Sign In to ReLoop"}
              </button>
            </div>
          </div>

          <div className="card">
            <h2 style={{ marginTop: 0, fontSize: 18 }}>One-Click Industrial Pilot Personas</h2>
            <p style={{ color: "var(--muted)", fontSize: 13 }}>
              Explore role-isolated workflows across Dhaka Knitwear, EcoPoly Recycling, SGS Lab, GreenHaul, and BRAC Trade Finance:
            </p>
            <div style={{ display: "grid", gap: 9, marginTop: 12 }}>
              {DEMO_PERSONAS.map((p) => (
                <button
                  key={p.email}
                  className="btn btn-secondary"
                  style={{ justifyContent: "space-between", width: "100%", textAlign: "left", padding: "10px 12px" }}
                  onClick={() => {
                    setEmail(p.email);
                    setPassword(p.password);
                    handleLogin(p.email, p.password);
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 600 }}>{p.label}</div>
                    <div style={{ fontSize: 11, color: "var(--muted)" }}>{p.email}</div>
                  </div>
                  <span className="badge badge-cyan">{p.tag}</span>
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div style={{ minHeight: "100vh", display: "flex", flexDirection: "column" }}>
      {/* Top Enterprise Header */}
      <header
        style={{
          borderBottom: "1px solid var(--border)",
          background: "rgba(7, 17, 26, 0.9)",
          backdropFilter: "blur(10px)",
          position: "sticky",
          top: 0,
          zIndex: 30,
          padding: "12px 24px",
          display: "flex",
          flexWrap: "wrap",
          alignItems: "center",
          justifyContent: "space-between",
          gap: 12,
        }}
      >
        <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
          <Recycle color="#10b981" size={24} />
          <div>
            <div style={{ fontWeight: 800, fontSize: 17 }}>
              ReLoop <span style={{ color: "#10b981", fontWeight: 600 }}>Enterprise OS</span>
            </div>
            <div style={{ fontSize: 11, color: "var(--muted)" }}>
              {session.fullName} · {session.activeRoles.join(", ") || "VIEWER"}
            </div>
          </div>
        </div>

        <div style={{ display: "flex", alignItems: "center", gap: 10, flexWrap: "wrap" }}>
          {session.memberships.length > 0 && (
            <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
              <Building2 size={15} color="#06b6d4" />
              <select
                className="input"
                style={{ width: "auto", minWidth: 250, padding: "6px 10px" }}
                value={session.activeOrganizationId || ""}
                onChange={(e) => handleSwitchOrg(e.target.value)}
              >
                {session.memberships.map((m) => (
                  <option key={m.organizationId} value={m.organizationId}>
                    {m.organizationName} ({m.ecosystem})
                  </option>
                ))}
              </select>
            </div>
          )}

          <button className="btn btn-secondary" onClick={refreshAll}>
            <RefreshCw size={14} /> Refresh
          </button>
          <button className="btn btn-danger" onClick={() => setSession(null)}>
            <LogOut size={14} /> Sign Out
          </button>
        </div>
      </header>

      {/* Navigation Tabs */}
      <nav
        style={{
          display: "flex",
          gap: 6,
          padding: "10px 24px",
          borderBottom: "1px solid var(--border)",
          overflowX: "auto",
          background: "rgba(14, 27, 40, 0.7)",
        }}
      >
        {TABS.map((t) => (
          <button
            key={t.key}
            className={`btn ${tab === t.key ? "btn-primary" : "btn-secondary"}`}
            style={{ whiteSpace: "nowrap" }}
            onClick={() => setTab(t.key)}
          >
            {t.icon} {t.label}
          </button>
        ))}
      </nav>

      {/* Toast Notification */}
      {toast && (
        <div style={{ padding: "10px 24px 0" }}>
          <div
            className="card"
            style={{
              padding: "10px 14px",
              borderColor: toast.type === "err" ? "var(--rose)" : "var(--emerald)",
              color: toast.type === "err" ? "#fda4af" : "#6ee7b7",
            }}
          >
            {toast.msg}
          </div>
        </div>
      )}

      {/* Main Content */}
      <main style={{ padding: "20px 24px 48px", maxWidth: 1440, width: "100%", margin: "0 auto" }}>
        {/* TAB 1: OVERVIEW */}
        {tab === "overview" && dashboard && (
          <div style={{ display: "grid", gap: 18 }}>
            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(210px, 1fr))", gap: 14 }}>
              <KpiCard title="Active Organizations" value={dashboard.activeOrganizations} sub="6 ecosystems verified" icon={<Building2 color="#06b6d4" />} />
              <KpiCard title="Recycled Output" value={`${Number(dashboard.circularity.totalRecycledOutputKg).toLocaleString()} kg`} sub={`Yield: ${dashboard.circularity.averageYieldPct}%`} icon={<Recycle color="#10b981" />} />
              <KpiCard title="Avoided Emissions" value={`${Number(dashboard.circularity.avoidedEmissionsKgCo2e).toLocaleString()} kg CO₂e`} sub={`Direct: ${dashboard.circularity.directProcessingEmissionsKgCo2e} kg`} icon={<Leaf color="#34d399" />} />
              <KpiCard title="Published Marketplace" value={dashboard.publishedMarketplaceListings} sub={`Total streams: ${dashboard.totalWasteListings}`} icon={<Layers color="#60a5fa" />} />
              <KpiCard title="Digital Passports" value={dashboard.issuedDigitalPassports} sub="Tamper-evident QR lineage" icon={<Award color="#fbbf24" />} />
              <KpiCard title="Open Disputes" value={dashboard.openDisputes} sub={`Journal Entries: ${dashboard.postedJournalEntries}`} icon={<ShieldAlert color="#fb7185" />} />
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1.2fr 1fr", gap: 16 }}>
              <div className="card">
                <h3 style={{ marginTop: 0 }}>Methodology-Verified Circularity &amp; Carbon Ledger</h3>
                <p style={{ fontSize: 13, color: "var(--muted)" }}>
                  Methodology: <strong style={{ color: "var(--text)" }}>{dashboard.circularity.methodologyVersion}</strong>
                </p>
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12, marginTop: 12 }}>
                  <div className="card" style={{ background: "#09141f" }}>
                    <div style={{ fontSize: 12, color: "var(--muted)" }}>Landfill Diverted</div>
                    <div style={{ fontSize: 22, fontWeight: 700, color: "#10b981" }}>
                      {Number(dashboard.circularity.totalDivertedFromLandfillKg).toLocaleString()} kg
                    </div>
                  </div>
                  <div className="card" style={{ background: "#09141f" }}>
                    <div style={{ fontSize: 12, color: "var(--muted)" }}>Net Climate Benefit</div>
                    <div style={{ fontSize: 22, fontWeight: 700, color: "#06b6d4" }}>
                      {Number(dashboard.circularity.netClimateBenefitKgCo2e).toLocaleString()} kg CO₂e
                    </div>
                  </div>
                </div>
                <div style={{ marginTop: 14, fontSize: 12, color: "var(--muted)" }}>
                  Active Context: <strong>{activeOrg?.organizationName || "Global Admin"}</strong> · Roles:{" "}
                  <span style={{ color: "#6ee7b7" }}>{session.activeRoles.join(", ")}</span>
                </div>
              </div>

              <div className="card">
                <h3 style={{ marginTop: 0 }}>Immutable Audit Trail</h3>
                <div style={{ maxHeight: 240, overflowY: "auto", display: "grid", gap: 8 }}>
                  {auditLogs.slice(0, 12).map((a) => (
                    <div key={a.id} style={{ borderBottom: "1px solid var(--border)", paddingBottom: 6, fontSize: 12 }}>
                      <div style={{ display: "flex", justifyContent: "space-between" }}>
                        <span className="badge badge-cyan">{a.action}</span>
                        <span style={{ color: "var(--muted)" }}>{new Date(a.createdAt).toLocaleTimeString()}</span>
                      </div>
                      <div style={{ marginTop: 3, color: "var(--muted)" }}>
                        {a.entityType} · {a.details}
                      </div>
                    </div>
                  ))}
                  {auditLogs.length === 0 && <div style={{ color: "var(--muted)", fontSize: 13 }}>No audit events recorded in current tenant yet.</div>}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: WASTE & LIFECYCLE */}
        {tab === "waste" && (
          <div style={{ display: "grid", gridTemplateColumns: "360px 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Register Industrial Waste Stream</h3>
              <div style={{ display: "grid", gap: 10 }}>
                <input
                  className="input"
                  placeholder="Material Title"
                  value={newWaste.title}
                  onChange={(e) => setNewWaste({ ...newWaste, title: e.target.value })}
                />
                <textarea
                  className="input"
                  rows={2}
                  placeholder="Description & Packaging"
                  value={newWaste.description}
                  onChange={(e) => setNewWaste({ ...newWaste, description: e.target.value })}
                />
                <select
                  className="input"
                  value={newWaste.materialCategory}
                  onChange={(e) => setNewWaste({ ...newWaste, materialCategory: e.target.value })}
                >
                  {[
                    "TEXTILE_SCRAP",
                    "PLASTIC_HDPE",
                    "PLASTIC_PET",
                    "PLASTIC_PP",
                    "METAL_ALUMINUM",
                    "METAL_STEEL",
                    "PAPER_CARDBOARD",
                    "CHEMICAL_SOLVENT",
                    "E_WASTE",
                  ].map((c) => (
                    <option key={c} value={c}>{c}</option>
                  ))}
                </select>
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 8 }}>
                  <select
                    className="input"
                    value={newWaste.hazardLevel}
                    onChange={(e) => setNewWaste({ ...newWaste, hazardLevel: e.target.value })}
                  >
                    <option value="LOW">LOW HAZARD</option>
                    <option value="MODERATE">MODERATE</option>
                    <option value="HIGH">HIGH</option>
                    <option value="HAZARDOUS_RESTRICTED">HAZARDOUS_RESTRICTED</option>
                  </select>
                  <input
                    className="input"
                    placeholder="Grade"
                    value={newWaste.materialGrade}
                    onChange={(e) => setNewWaste({ ...newWaste, materialGrade: e.target.value })}
                  />
                </div>
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 8 }}>
                  <input
                    className="input"
                    type="number"
                    placeholder="Qty (kg)"
                    value={newWaste.totalQuantityKg}
                    onChange={(e) => setNewWaste({ ...newWaste, totalQuantityKg: Number(e.target.value) })}
                  />
                  <input
                    className="input"
                    type="number"
                    placeholder="Price/kg (BDT)"
                    value={newWaste.expectedPricePerKg}
                    onChange={(e) => setNewWaste({ ...newWaste, expectedPricePerKg: Number(e.target.value) })}
                  />
                </div>
                <button
                  className="btn btn-primary"
                  onClick={async () => {
                    try {
                      await apiFetch(
                        "/waste/listings",
                        {
                          method: "POST",
                          body: JSON.stringify({ ...newWaste, currency: "BDT", latitude: 23.95, longitude: 90.28, recurring: false }),
                        },
                        session.accessToken,
                        session.activeOrganizationId
                      );
                      notify("ok", "Waste listing registered in CREATED state");
                      refreshAll();
                    } catch (e: any) {
                      notify("err", e.message);
                    }
                  }}
                >
                  Register Waste Batch
                </button>
              </div>
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Organization Waste Streams &amp; State Machine</h3>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Code &amp; Material</th>
                      <th>Category / Hazard</th>
                      <th>Qty (Avail / Total)</th>
                      <th>State</th>
                      <th>Lifecycle Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {myWaste.map((w) => (
                      <tr key={w.id}>
                        <td>
                          <strong>{w.listingCode}</strong>
                          <div style={{ fontSize: 12, color: "var(--muted)" }}>{w.title}</div>
                          <div style={{ fontSize: 11, color: "#67e8f9" }}>AI Route: {w.aiSuggestedRoute}</div>
                        </td>
                        <td>
                          <span className="badge">{w.materialCategory}</span>
                          <div style={{ marginTop: 4 }}>
                            <span className={`badge ${w.hazardLevel === "LOW" ? "badge-green" : "badge-red"}`}>
                              {w.hazardLevel}
                            </span>
                          </div>
                        </td>
                        <td>
                          {Number(w.availableQuantityKg).toLocaleString()} / {Number(w.totalQuantityKg).toLocaleString()} kg
                          <div style={{ fontSize: 11, color: "var(--muted)" }}>{w.expectedPricePerKg} {w.currency}/kg</div>
                        </td>
                        <td>
                          <span className="badge badge-cyan">{w.lifecycleState}</span>
                        </td>
                        <td>
                          <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
                            {w.lifecycleState === "CREATED" && (
                              <button
                                className="btn btn-secondary"
                                onClick={async () => {
                                  try {
                                    await apiFetch(
                                      `/waste/listings/${w.id}/classify`,
                                      {
                                        method: "POST",
                                        body: JSON.stringify({
                                          materialCategory: w.materialCategory,
                                          materialGrade: w.materialGrade,
                                          hazardLevel: w.hazardLevel,
                                        }),
                                      },
                                      session.accessToken,
                                      session.activeOrganizationId
                                    );
                                    notify("ok", "Classified");
                                    refreshAll();
                                  } catch (e: any) {
                                    notify("err", e.message);
                                  }
                                }}
                              >
                                Classify
                              </button>
                            )}
                            {w.lifecycleState === "CLASSIFIED" && (
                              <button
                                className="btn btn-secondary"
                                onClick={async () => {
                                  try {
                                    await apiFetch(`/waste/listings/${w.id}/submit-verification`, { method: "POST" }, session.accessToken, session.activeOrganizationId);
                                    notify("ok", "Submitted to Multi-Level Approval Workflow");
                                    refreshAll();
                                  } catch (e: any) {
                                    notify("err", e.message);
                                  }
                                }}
                              >
                                Submit Verification
                              </button>
                            )}
                            {(w.lifecycleState === "CLASSIFIED" || w.lifecycleState === "VERIFIED") && (
                              <button
                                className="btn btn-primary"
                                onClick={async () => {
                                  try {
                                    await apiFetch(`/waste/listings/${w.id}/publish`, { method: "POST" }, session.accessToken, session.activeOrganizationId);
                                    notify("ok", "Published to Marketplace");
                                    refreshAll();
                                  } catch (e: any) {
                                    notify("err", e.message);
                                  }
                                }}
                              >
                                Publish
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 3: APPROVALS & LAB */}
        {tab === "approvals" && (
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Conditional Multi-Level Approval Engine</h3>
              {workflows.map((wf) => (
                <div key={wf.instance.id} className="card" style={{ background: "#09141f", marginBottom: 12 }}>
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <strong>{wf.instance.policyName}</strong>
                    <span className={`badge ${wf.instance.status === "APPROVED" ? "badge-green" : "badge-amber"}`}>
                      {wf.instance.status}
                    </span>
                  </div>
                  <div style={{ display: "grid", gap: 8, marginTop: 10 }}>
                    {wf.steps.map((s: any) => (
                      <div key={s.id} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: 12, borderTop: "1px solid var(--border)", paddingTop: 6 }}>
                        <div>
                          Step {s.stepOrder}: <strong>{s.requiredRole}</strong>
                        </div>
                        <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
                          <span className={`badge ${s.status === "APPROVED" ? "badge-green" : s.status === "REJECTED" ? "badge-red" : "badge-amber"}`}>
                            {s.status}
                          </span>
                          {s.status === "PENDING" && (
                            <button
                              className="btn btn-primary"
                              style={{ padding: "4px 8px", fontSize: 11 }}
                              onClick={async () => {
                                try {
                                  await apiFetch(
                                    `/workflows/${wf.instance.id}/steps/${s.id}/decide`,
                                    { method: "POST", body: JSON.stringify({ approve: true, comment: "Approved via console" }) },
                                    session.accessToken,
                                    session.activeOrganizationId
                                  );
                                  notify("ok", `Approved step ${s.requiredRole}`);
                                  refreshAll();
                                } catch (e: any) {
                                  notify("err", e.message);
                                }
                              }}
                            >
                              Approve
                            </button>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Laboratory Quality Inspections (Segregation of Duties)</h3>
              {inspections.map((ins) => (
                <div key={ins.id} className="card" style={{ background: "#09141f", marginBottom: 12 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>Report: {ins.labReportRef || "Pending Sample"}</strong>
                    <span className="badge badge-cyan">{ins.status}</span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 6 }}>
                    Contamination: {ins.contaminationPct ?? "-"}% · Moisture: {ins.moisturePct ?? "-"}% · Grade: {ins.assignedGrade ?? "-"}
                  </div>
                  <div style={{ fontSize: 11, color: "#fcd34d", marginTop: 4 }}>
                    {ins.independentReviewRequired ? "Independent Approver Required (Self-approval blocked)" : "Standard Review"}
                  </div>
                  <div style={{ display: "flex", gap: 8, marginTop: 10 }}>
                    {ins.status === "RESULTS_SUBMITTED" && (
                      <button
                        className="btn btn-primary"
                        onClick={async () => {
                          try {
                            await apiFetch(
                              `/inspections/${ins.id}/approve`,
                              { method: "POST", body: JSON.stringify({ approved: true, notes: "Verified quality grade" }) },
                              session.accessToken,
                              session.activeOrganizationId
                            );
                            notify("ok", "Inspection approved");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Independent Final Approve
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 4: MARKETPLACE & AI MATCH */}
        {tab === "marketplace" && (
          <div style={{ display: "grid", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Smart Buyer-Seller Matching Engine (Weighted Multi-Factor Score)</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))", gap: 10 }}>
                <select className="input" value={matchForm.desiredCategory} onChange={(e) => setMatchForm({ ...matchForm, desiredCategory: e.target.value })}>
                  <option value="TEXTILE_SCRAP">TEXTILE_SCRAP</option>
                  <option value="PLASTIC_HDPE">PLASTIC_HDPE</option>
                  <option value="METAL_ALUMINUM">METAL_ALUMINUM</option>
                </select>
                <input className="input" type="number" placeholder="Req Qty (kg)" value={matchForm.requiredQuantityKg} onChange={(e) => setMatchForm({ ...matchForm, requiredQuantityKg: Number(e.target.value) })} />
                <input className="input" type="number" placeholder="Max BDT/kg" value={matchForm.maxPricePerKg} onChange={(e) => setMatchForm({ ...matchForm, maxPricePerKg: Number(e.target.value) })} />
                <button
                  className="btn btn-primary"
                  onClick={async () => {
                    try {
                      const res = await apiFetch<any[]>(
                        "/marketplace/match",
                        {
                          method: "POST",
                          body: JSON.stringify({ ...matchForm, buyerLatitude: 23.9999, buyerLongitude: 90.4203 }),
                        },
                        session.accessToken,
                        session.activeOrganizationId
                      );
                      setMatches(res);
                      notify("ok", `Ranked ${res.length} industrial suppliers`);
                    } catch (e: any) {
                      notify("err", e.message);
                    }
                  }}
                >
                  <Sparkles size={14} /> Run Smart Match
                </button>
              </div>
              {matches.length > 0 && (
                <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(280px, 1fr))", gap: 12, marginTop: 14 }}>
                  {matches.map((m) => (
                    <div key={m.listing.id} className="card" style={{ background: "#09141f" }}>
                      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                        <strong>{m.listing.listingCode}</strong>
                        <span className="badge badge-green">Match: {m.totalScore}%</span>
                      </div>
                      <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 4 }}>
                        {m.supplierName} · {m.distanceKm} km away
                      </div>
                      <div style={{ fontSize: 11, color: "#67e8f9", marginTop: 6 }}>
                        Material {m.breakdown.materialCompatibility} · Quality {m.breakdown.qualityCompatibility} · Qty {m.breakdown.quantityAvailability} · Price {m.breakdown.priceCompetitiveness} · Trust {m.breakdown.supplierReliability}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Live Industrial Waste &amp; Secondary Material Marketplace</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(340px, 1fr))", gap: 14 }}>
                {marketplace.map((l) => (
                  <div key={l.id} className="card" style={{ background: "#09141f" }}>
                    <div style={{ display: "flex", justifyContent: "space-between" }}>
                      <span className="badge badge-cyan">{l.materialCategory}</span>
                      <span className="badge badge-green">{l.lifecycleState}</span>
                    </div>
                    <h4 style={{ margin: "8px 0 4px" }}>{l.title}</h4>
                    <div style={{ fontSize: 12, color: "var(--muted)" }}>
                      {l.listingCode} · {l.city} · Grade {l.materialGrade}
                    </div>
                    <div style={{ marginTop: 10, fontSize: 14, fontWeight: 700 }}>
                      {Number(l.availableQuantityKg).toLocaleString()} kg available · {l.expectedPricePerKg} {l.currency}/kg
                    </div>

                    <div style={{ display: "flex", gap: 8, marginTop: 12 }}>
                      <button
                        className="btn btn-primary"
                        onClick={async () => {
                          try {
                            await apiFetch(
                              "/marketplace/offers",
                              {
                                method: "POST",
                                body: JSON.stringify({
                                  listingId: l.id,
                                  offerType: "BUYER_OFFER",
                                  quantityKg: Math.min(2000, Number(l.availableQuantityKg)),
                                  pricePerKg: l.expectedPricePerKg,
                                  notes: "Industrial purchase offer",
                                }),
                              },
                              session.accessToken,
                              session.activeOrganizationId
                            );
                            notify("ok", "Purchase offer submitted");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Submit Offer (2,000 kg)
                      </button>
                    </div>

                    {(offersByListing[l.id] || []).length > 0 && (
                      <div style={{ marginTop: 12, borderTop: "1px solid var(--border)", paddingTop: 8 }}>
                        <div style={{ fontSize: 11, color: "var(--muted)", marginBottom: 4 }}>Offers on this listing:</div>
                        {(offersByListing[l.id] || []).map((o) => (
                          <div key={o.id} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: 12, marginTop: 4 }}>
                            <span>
                              {Number(o.quantityKg).toLocaleString()} kg @ {o.pricePerKg} ({o.status})
                            </span>
                            {(o.status === "SUBMITTED" || o.status === "COUNTERED") && (
                              <button
                                className="btn btn-secondary"
                                style={{ padding: "3px 8px", fontSize: 11 }}
                                onClick={async () => {
                                  try {
                                    await apiFetch(`/marketplace/offers/${o.id}/accept`, { method: "POST" }, session.accessToken, session.activeOrganizationId);
                                    notify("ok", "Offer accepted & Digital Contract created!");
                                    refreshAll();
                                  } catch (e: any) {
                                    notify("err", e.message);
                                  }
                                }}
                              >
                                Accept &amp; Contract
                              </button>
                            )}
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* TAB 5: CONTRACTS & LOGISTICS / WEIGHBRIDGE */}
        {tab === "logistics" && (
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Digital Contracts</h3>
              {contracts.map((c) => (
                <div key={c.id} className="card" style={{ background: "#09141f", marginBottom: 10 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>{c.contractNumber}</strong>
                    <span className="badge badge-cyan">{c.status}</span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 4 }}>
                    {Number(c.agreedQuantityKg).toLocaleString()} kg @ {c.unitPrice} {c.currency} ={" "}
                    <strong style={{ color: "var(--text)" }}>{Number(c.totalValue).toLocaleString()} {c.currency}</strong>
                  </div>
                  <div style={{ fontSize: 11, color: "var(--muted)", marginTop: 4 }}>
                    Seller Signed: {c.sellerSigned ? "Yes" : "No"} · Buyer Signed: {c.buyerSigned ? "Yes" : "No"}
                  </div>
                  <div style={{ display: "flex", gap: 8, marginTop: 8 }}>
                    {c.status === "DRAFT" && (
                      <button
                        className="btn btn-primary"
                        onClick={async () => {
                          try {
                            await apiFetch(`/contracts/${c.id}/sign`, { method: "POST" }, session.accessToken, session.activeOrganizationId);
                            notify("ok", "Contract signed");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Sign Contract
                      </button>
                    )}
                    {c.status === "ACTIVE_SIGNED" && (
                      <button
                        className="btn btn-secondary"
                        onClick={async () => {
                          try {
                            await apiFetch("/shipments", { method: "POST", body: JSON.stringify({ contractId: c.id }) }, session.accessToken, session.activeOrganizationId);
                            notify("ok", "Shipment scheduled for contract");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Create Shipment
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Shipments &amp; Weighbridge Discrepancy Engine</h3>
              {shipments.map((s) => (
                <div key={s.id} className="card" style={{ background: "#09141f", marginBottom: 10 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>{s.shipmentCode}</strong>
                    <span className={`badge ${s.status === "WEIGHT_DISPUTED" ? "badge-red" : "badge-green"}`}>{s.status}</span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 4 }}>
                    Driver: {s.driverName || "Unassigned"} ({s.vehiclePlate || "-"})
                  </div>
                  <div style={{ fontSize: 12, marginTop: 4 }}>
                    Origin Weight: <strong>{s.originWeightKg ?? "-"} kg</strong> · Dest Weight:{" "}
                    <strong>{s.destinationWeightKg ?? "-"} kg</strong> · Variance:{" "}
                    <span style={{ color: Number(s.discrepancyKg) > 200 ? "#fda4af" : "#6ee7b7" }}>
                      {s.discrepancyKg ?? 0} kg
                    </span>
                  </div>
                  <div style={{ display: "flex", gap: 6, flexWrap: "wrap", marginTop: 8 }}>
                    {s.status === "CREATED" && (
                      <button
                        className="btn btn-secondary"
                        onClick={async () => {
                          try {
                            await apiFetch(
                              `/shipments/${s.id}/assign-driver`,
                              { method: "POST", body: JSON.stringify({ vehiclePlate: "DHAKA-TA-9910", driverName: "Md. Rahim", driverPhone: "+8801711000000" }) },
                              session.accessToken,
                              session.activeOrganizationId
                            );
                            notify("ok", "Driver assigned");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Assign Driver
                      </button>
                    )}
                    {s.status === "DRIVER_ASSIGNED" && (
                      <button
                        className="btn btn-primary"
                        onClick={async () => {
                          try {
                            await apiFetch(
                              `/shipments/${s.id}/dispatch`,
                              { method: "POST", body: JSON.stringify({ grossWeightKg: 16200, tareWeightKg: 6200, proofOfPickupRef: "POP-001" }) },
                              session.accessToken,
                              session.activeOrganizationId
                            );
                            notify("ok", "Dispatched with 10,000 kg origin slip");
                            refreshAll();
                          } catch (e: any) {
                            notify("err", e.message);
                          }
                        }}
                      >
                        Dispatch (10,000 kg)
                      </button>
                    )}
                    {s.status === "IN_TRANSIT" && (
                      <>
                        <button
                          className="btn btn-primary"
                          onClick={async () => {
                            try {
                              await apiFetch(
                                `/shipments/${s.id}/deliver`,
                                { method: "POST", body: JSON.stringify({ grossWeightKg: 16180, tareWeightKg: 6200, proofOfDeliveryRef: "POD-OK" }) },
                                session.accessToken,
                                session.activeOrganizationId
                              );
                              notify("ok", "Delivered within tolerance");
                              refreshAll();
                            } catch (e: any) {
                              notify("err", e.message);
                            }
                          }}
                        >
                          Deliver (9,980 kg OK)
                        </button>
                        <button
                          className="btn btn-danger"
                          onClick={async () => {
                            try {
                              await apiFetch(
                                `/shipments/${s.id}/deliver`,
                                { method: "POST", body: JSON.stringify({ grossWeightKg: 15500, tareWeightKg: 6200, proofOfDeliveryRef: "POD-SHORT" }) },
                                session.accessToken,
                                session.activeOrganizationId
                              );
                              notify("err", "Weight variance exceeded tolerance -> Auto WEIGHT_DISPUTE raised!");
                              refreshAll();
                            } catch (e: any) {
                              notify("err", e.message);
                            }
                          }}
                        >
                          Simulate 700 kg Shortfall
                        </button>
                      </>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 6: RECYCLING & DIGITAL TWIN */}
        {tab === "recycling" && (
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Digital Twin — Plant Capacity &amp; Yield Simulator</h3>
              <div style={{ display: "grid", gap: 10 }}>
                <select className="input" value={twinForm.materialCategory} onChange={(e) => setTwinForm({ ...twinForm, materialCategory: e.target.value })}>
                  <option value="PLASTIC_HDPE">PLASTIC_HDPE (78% yield)</option>
                  <option value="TEXTILE_SCRAP">TEXTILE_SCRAP (74% yield)</option>
                  <option value="METAL_ALUMINUM">METAL_ALUMINUM (90% yield)</option>
                </select>
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 8 }}>
                  <div>
                    <label style={{ fontSize: 11, color: "var(--muted)" }}>Monthly Input (Tons)</label>
                    <input className="input" type="number" value={twinForm.plannedMonthlyInputTons} onChange={(e) => setTwinForm({ ...twinForm, plannedMonthlyInputTons: Number(e.target.value) })} />
                  </div>
                  <div>
                    <label style={{ fontSize: 11, color: "var(--muted)" }}>Plant Daily Cap (Tons/day)</label>
                    <input className="input" type="number" step="0.5" value={twinForm.plantDailyCapacityTons} onChange={(e) => setTwinForm({ ...twinForm, plantDailyCapacityTons: Number(e.target.value) })} />
                  </div>
                </div>
                <button
                  className="btn btn-primary"
                  onClick={async () => {
                    try {
                      const res = await apiFetch<any>("/digital-twin/simulate", { method: "POST", body: JSON.stringify(twinForm) }, session.accessToken, session.activeOrganizationId);
                      setTwinResult(res);
                    } catch (e: any) {
                      notify("err", e.message);
                    }
                  }}
                >
                  Run What-If Plant Simulation
                </button>
              </div>
              {twinResult && (
                <div className="card" style={{ background: "#09141f", marginTop: 14 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>Projected Output: {Number(twinResult.expectedRecycledOutputKg).toLocaleString()} kg</strong>
                    <span className={`badge ${twinResult.capacityWarning ? "badge-red" : "badge-green"}`}>
                      Util: {twinResult.capacityUtilizationPct}%
                    </span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 6 }}>
                    Secondary Recoverable: {twinResult.expectedSecondaryRecoverableKg} kg · Process Loss: {twinResult.expectedResidualLossKg} kg
                  </div>
                  <div style={{ fontSize: 12, marginTop: 6 }}>
                    Electricity: {twinResult.estimatedElectricityKwh} kWh ({twinResult.estimatedElectricityCost} BDT) · Shifts: {twinResult.requiredManpowerShifts}
                  </div>
                  <div style={{ fontSize: 12, color: "#10b981", marginTop: 6 }}>
                    Projected Revenue: {Number(twinResult.projectedRevenue).toLocaleString()} BDT · Avoided CO₂e: {Number(twinResult.avoidedEmissionsKgCo2e).toLocaleString()} kg
                  </div>
                  <div style={{ fontSize: 12, color: "#67e8f9", marginTop: 6 }}>{twinResult.recommendation}</div>
                </div>
              )}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Recycling Processing Batches (Mass-Balance Verified)</h3>
              {batches.map((b) => (
                <div key={b.id} className="card" style={{ background: "#09141f", marginBottom: 10 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>{b.batchCode} — {b.outputProductName}</strong>
                    <span className="badge badge-green">Yield {b.yieldPct}%</span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 6 }}>
                    Input: {Number(b.inputQuantityKg).toLocaleString()} kg → Recycled: {Number(b.recycledOutputKg).toLocaleString()} kg + Secondary: {Number(b.secondaryOutputKg).toLocaleString()} kg + Loss: {Number(b.processLossKg).toLocaleString()} kg
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 7: DIGITAL PASSPORTS */}
        {tab === "passports" && (
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Public QR Material Passport Verification</h3>
              <div style={{ display: "flex", gap: 8 }}>
                <input className="input" value={passportQuery} onChange={(e) => setPassportQuery(e.target.value)} placeholder="Passport Code e.g. DPP-BD-TEX-2026" />
                <button
                  className="btn btn-primary"
                  onClick={async () => {
                    try {
                      const res = await apiFetch<any>(`/passports/verify/${passportQuery}`);
                      setVerifiedPassport(res);
                    } catch (e: any) {
                      notify("err", e.message);
                    }
                  }}
                >
                  Verify QR
                </button>
              </div>
              {verifiedPassport && (
                <div className="card" style={{ background: "#09141f", marginTop: 14 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>{verifiedPassport.passport.passportCode}</strong>
                    <span className={`badge ${verifiedPassport.verificationStatus === "VALID_AUTHENTIC" ? "badge-green" : "badge-red"}`}>
                      {verifiedPassport.verificationStatus}
                    </span>
                  </div>
                  <div style={{ marginTop: 8, fontSize: 13 }}>{verifiedPassport.passport.materialName}</div>
                  <div style={{ marginTop: 6, fontSize: 12, color: "var(--muted)" }}>{verifiedPassport.passport.provenanceSummary}</div>
                  <div style={{ marginTop: 8, fontSize: 12, color: "#10b981" }}>
                    Carbon Avoided: {Number(verifiedPassport.passport.carbonAvoidedKg).toLocaleString()} kg CO₂e ({verifiedPassport.passport.methodologyVersion})
                  </div>
                </div>
              )}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Issued Digital Material Passports</h3>
              {passports.map((p) => (
                <div key={p.id} className="card" style={{ background: "#09141f", marginBottom: 10 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <strong>{p.passportCode}</strong>
                    <span className={`badge ${p.revoked ? "badge-red" : "badge-green"}`}>{p.revoked ? "REVOKED" : "ACTIVE"}</span>
                  </div>
                  <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 4 }}>{p.materialName}</div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 8: FINANCE & LEDGER */}
        {tab === "finance" && (
          <div style={{ display: "grid", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Append-Only Double-Entry Financial Ledger (Debit = Credit)</h3>
              {ledger.map((j) => (
                <div key={j.entry.id} className="card" style={{ background: "#09141f", marginBottom: 12 }}>
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <div>
                      <strong>{j.entry.referenceId}</strong>
                      <div style={{ fontSize: 12, color: "var(--muted)" }}>{j.entry.description}</div>
                    </div>
                    <span className="badge badge-green">
                      Balanced: {Number(j.totalDebit).toLocaleString()} = {Number(j.totalCredit).toLocaleString()}
                    </span>
                  </div>
                  <div className="table-wrap" style={{ marginTop: 8 }}>
                    <table>
                      <thead>
                        <tr><th>Account</th><th>Debit</th><th>Credit</th></tr>
                      </thead>
                      <tbody>
                        {j.lines.map((ln: any) => (
                          <tr key={ln.id}>
                            <td>{ln.accountCode}</td>
                            <td>{Number(ln.debit) > 0 ? Number(ln.debit).toLocaleString() : "-"}</td>
                            <td>{Number(ln.credit) > 0 ? Number(ln.credit).toLocaleString() : "-"}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 9: COMPLIANCE, IOT & OFFLINE SYNC */}
        {tab === "compliance" && (
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>IoT Edge Sensors &amp; Threshold Alerts</h3>
              <div style={{ display: "flex", gap: 8, marginBottom: 12 }}>
                <input className="input" value={telemetryForm.deviceCode} onChange={(e) => setTelemetryForm({ ...telemetryForm, deviceCode: e.target.value })} />
                <input className="input" type="number" value={telemetryForm.metricValue} onChange={(e) => setTelemetryForm({ ...telemetryForm, metricValue: Number(e.target.value) })} />
                <button
                  className="btn btn-primary"
                  onClick={async () => {
                    try {
                      await apiFetch("/iot/telemetry", { method: "POST", body: JSON.stringify(telemetryForm) }, session.accessToken, session.activeOrganizationId);
                      notify("ok", "IoT telemetry ingested");
                      refreshAll();
                    } catch (e: any) {
                      notify("err", e.message);
                    }
                  }}
                >
                  Send Sensor Data
                </button>
              </div>
              {iotReadings.slice(0, 6).map((r) => (
                <div key={r.id} style={{ display: "flex", justifyContent: "space-between", fontSize: 12, padding: "6px 0", borderBottom: "1px solid var(--border)" }}>
                  <span>{r.metricName}: <strong>{r.metricValue} {r.unit}</strong></span>
                  <span className={`badge ${r.thresholdAlertTriggered ? "badge-red" : "badge-green"}`}>
                    {r.thresholdAlertTriggered ? "THRESHOLD ALERT" : "NORMAL"}
                  </span>
                </div>
              ))}
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Offline-First Field Sync &amp; Disputes</h3>
              <button
                className="btn btn-secondary"
                style={{ marginBottom: 12 }}
                onClick={async () => {
                  try {
                    const opId = `OFFLINE-${Date.now()}`;
                    const res = await apiFetch<any>(
                      "/sync/batch",
                      {
                        method: "POST",
                        body: JSON.stringify({
                          deviceId: "FIELD-TAB-BD-09",
                          operations: [
                            { operationId: opId, operationType: "OFFLINE_QR_SCAN", summary: "Scanned 4 bales offline", conflictDetected: false },
                            { operationId: opId, operationType: "OFFLINE_QR_SCAN", summary: "Duplicate retry", conflictDetected: false },
                          ],
                        }),
                      },
                      session.accessToken,
                      session.activeOrganizationId
                    );
                    notify("ok", `Applied: ${res.appliedCount}, Duplicate Ignored: ${res.duplicateIgnoredCount}`);
                    refreshAll();
                  } catch (e: any) {
                    notify("err", e.message);
                  }
                }}
              >
                <WifiOff size={14} /> Simulate Idempotent Offline Batch Sync
              </button>
              <div style={{ fontSize: 12, color: "var(--muted)", marginBottom: 8 }}>Synced Operations: {syncHistory.length}</div>
              <h4 style={{ margin: "12px 0 6px" }}>Active Disputes ({disputes.length})</h4>
              {disputes.map((d) => (
                <div key={d.id} className="card" style={{ background: "#09141f", marginBottom: 8 }}>
                  <div style={{ display: "flex", justifyContent: "space-between" }}>
                    <span className="badge badge-red">{d.disputeType}</span>
                    <span className="badge">{d.status}</span>
                  </div>
                  <div style={{ fontSize: 12, marginTop: 6 }}>{d.summary}</div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 10: ECOSYSTEM & 60+ ROLES */}
        {tab === "ecosystem" && (
          <div style={{ display: "grid", gap: 18 }}>
            <div className="card">
              <h3 style={{ marginTop: 0 }}>Participating Industrial Organizations ({orgs.length})</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(270px, 1fr))", gap: 12 }}>
                {orgs.map((o) => (
                  <div key={o.id} className="card" style={{ background: "#09141f" }}>
                    <div style={{ display: "flex", justifyContent: "space-between" }}>
                      <strong>{o.name}</strong>
                      <span className="badge badge-green">{o.verificationStatus}</span>
                    </div>
                    <div style={{ fontSize: 12, color: "var(--muted)", marginTop: 4 }}>
                      {o.category} · {o.city}, {o.countryCode} · Trust: {o.trustScore}
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="card">
              <h3 style={{ marginTop: 0 }}>Complete ReLoop Role Catalog ({roles.length} Human Roles across 6 Ecosystems)</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(240px, 1fr))", gap: 8 }}>
                {roles.map((r) => (
                  <div key={r.code} style={{ border: "1px solid var(--border)", borderRadius: 8, padding: "8px 10px", fontSize: 12 }}>
                    <div style={{ fontWeight: 700 }}>{r.code}</div>
                    <div style={{ fontSize: 11, color: "#67e8f9" }}>{r.ecosystem}</div>
                    <div style={{ fontSize: 11, color: "var(--muted)" }}>{r.description}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

function KpiCard({ title, value, sub, icon }: { title: string; value: string | number; sub: string; icon: React.ReactNode }) {
  return (
    <div className="card">
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <span style={{ fontSize: 12, color: "var(--muted)" }}>{title}</span>
        {icon}
      </div>
      <div style={{ fontSize: 24, fontWeight: 800, marginTop: 6 }}>{value}</div>
      <div style={{ fontSize: 11, color: "var(--muted)", marginTop: 4 }}>{sub}</div>
    </div>
  );
}
