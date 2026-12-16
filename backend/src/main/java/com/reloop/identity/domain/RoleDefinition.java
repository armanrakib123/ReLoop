package com.reloop.identity.domain;

import com.reloop.organization.domain.OrganizationCategory;

public enum RoleDefinition {
    // A. Waste Generator Organization (12 roles)
    ORGANIZATION_OWNER(OrganizationCategory.WASTE_GENERATOR, "Full organization administration"),
    FACTORY_MANAGER(OrganizationCategory.WASTE_GENERATOR, "Factory operations and listing approval"),
    WASTE_MANAGER(OrganizationCategory.WASTE_GENERATOR, "Waste generation & listing verification"),
    PRODUCTION_MANAGER(OrganizationCategory.WASTE_GENERATOR, "Production waste stream tracking"),
    WAREHOUSE_MANAGER(OrganizationCategory.WASTE_GENERATOR, "Waste storage & dispatch control"),
    INVENTORY_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Material quantity reconciliation"),
    QUALITY_CONTROL_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Initial quality checking"),
    SAFETY_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Hazard & safety compliance approval"),
    ENVIRONMENTAL_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Environmental permit & compliance review"),
    PROCUREMENT_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Waste disposal procurement"),
    FINANCE_OFFICER(OrganizationCategory.WASTE_GENERATOR, "Payment & invoice approval"),
    FACTORY_WORKER(OrganizationCategory.WASTE_GENERATOR, "Waste entry & QR scanning"),

    // B. Buyer & Recycler Organization (12 roles)
    BUYER(OrganizationCategory.BUYER_RECYCLER, "Material discovery & purchasing"),
    RECYCLER(OrganizationCategory.BUYER_RECYCLER, "Material recycling & processing"),
    RECYCLING_PLANT_MANAGER(OrganizationCategory.BUYER_RECYCLER, "Recycling plant operations"),
    MATERIAL_PROCESSING_ENGINEER(OrganizationCategory.BUYER_RECYCLER, "Processing specification & yield"),
    CHEMICAL_ENGINEER(OrganizationCategory.BUYER_RECYCLER, "Material composition review"),
    MATERIAL_SCIENTIST(OrganizationCategory.BUYER_RECYCLER, "Material properties analysis"),
    QUALITY_INSPECTOR(OrganizationCategory.BUYER_RECYCLER, "Material quality verification"),
    LAB_TECHNICIAN(OrganizationCategory.BUYER_RECYCLER, "Sample testing & lab result entry"),
    PROCUREMENT_MANAGER(OrganizationCategory.BUYER_RECYCLER, "Purchase & offer approval"),
    PRODUCTION_PLANNER(OrganizationCategory.BUYER_RECYCLER, "Material demand planning"),
    INVENTORY_CONTROLLER(OrganizationCategory.BUYER_RECYCLER, "Received material tracking"),
    SUSTAINABILITY_MANAGER(OrganizationCategory.BUYER_RECYCLER, "Carbon & circularity impact"),

    // C. Logistics & Transportation (10 roles)
    LOGISTICS_COMPANY_OWNER(OrganizationCategory.LOGISTICS, "Transport company administration"),
    LOGISTICS_MANAGER(OrganizationCategory.LOGISTICS, "Shipment planning & coordination"),
    DISPATCHER(OrganizationCategory.LOGISTICS, "Driver & vehicle assignment"),
    TRANSPORT_DRIVER(OrganizationCategory.LOGISTICS, "Material pickup & delivery execution"),
    VEHICLE_OWNER(OrganizationCategory.LOGISTICS, "Vehicle registration & capacity"),
    FLEET_MANAGER(OrganizationCategory.LOGISTICS, "Fleet maintenance & operations"),
    WAREHOUSE_OPERATOR(OrganizationCategory.LOGISTICS, "Loading & unloading"),
    WEIGHBRIDGE_OPERATOR(OrganizationCategory.LOGISTICS, "Origin & destination weight verification"),
    DELIVERY_COORDINATOR(OrganizationCategory.LOGISTICS, "Delivery confirmation & POD"),
    ROUTE_PLANNER(OrganizationCategory.LOGISTICS, "Route optimization & geofencing"),

    // D. Verification & Compliance Organizations (9 roles)
    INDEPENDENT_INSPECTOR(OrganizationCategory.VERIFICATION_COMPLIANCE, "Third-party material inspection"),
    ENVIRONMENTAL_AUDITOR(OrganizationCategory.VERIFICATION_COMPLIANCE, "Environmental & recycling audit"),
    GOVERNMENT_REGULATOR(OrganizationCategory.VERIFICATION_COMPLIANCE, "Jurisdiction regulatory monitoring"),
    COMPLIANCE_OFFICER(OrganizationCategory.VERIFICATION_COMPLIANCE, "Legal & Basel compliance review"),
    CERTIFICATION_AUTHORITY(OrganizationCategory.VERIFICATION_COMPLIANCE, "Digital certificate issuance & revocation"),
    LABORATORY_MANAGER(OrganizationCategory.VERIFICATION_COMPLIANCE, "Laboratory operations & sign-off"),
    LEGAL_OFFICER(OrganizationCategory.VERIFICATION_COMPLIANCE, "Contract & legal dispute review"),
    INSURANCE_OFFICER(OrganizationCategory.VERIFICATION_COMPLIANCE, "Shipment & cargo insurance"),
    SAFETY_AUDITOR(OrganizationCategory.VERIFICATION_COMPLIANCE, "Industrial safety inspection"),

    // E. Financial & Commercial Ecosystem (8 roles)
    BANK_REPRESENTATIVE(OrganizationCategory.FINANCIAL_COMMERCIAL, "Trade settlement & escrow banking"),
    PAYMENT_PROVIDER(OrganizationCategory.FINANCIAL_COMMERCIAL, "Payment gateway processing"),
    ACCOUNTANT(OrganizationCategory.FINANCIAL_COMMERCIAL, "Double-entry financial ledger records"),
    TAX_CONSULTANT(OrganizationCategory.FINANCIAL_COMMERCIAL, "VAT & tax documentation"),
    COMMERCIAL_BROKER(OrganizationCategory.FINANCIAL_COMMERCIAL, "Buyer-seller deal matching"),
    AUCTION_MANAGER(OrganizationCategory.FINANCIAL_COMMERCIAL, "Forward & reverse auction operations"),
    TRADE_FINANCE_OFFICER(OrganizationCategory.FINANCIAL_COMMERCIAL, "Cross-border & domestic trade finance"),
    DISPUTE_RESOLUTION_OFFICER(OrganizationCategory.FINANCIAL_COMMERCIAL, "Financial & weight dispute mediation"),

    // F. Platform & Community Ecosystem (9 roles -> total 60 roles)
    PLATFORM_SUPER_ADMIN(OrganizationCategory.PLATFORM_COMMUNITY, "Global platform administration"),
    REGIONAL_ADMIN(OrganizationCategory.PLATFORM_COMMUNITY, "Regional operations administration"),
    CUSTOMER_SUPPORT_AGENT(OrganizationCategory.PLATFORM_COMMUNITY, "User & tenant support"),
    COMMUNITY_MODERATOR(OrganizationCategory.PLATFORM_COMMUNITY, "Community & forum moderation"),
    ENVIRONMENTAL_SCIENTIST(OrganizationCategory.PLATFORM_COMMUNITY, "Emission factors & research"),
    RESEARCHER(OrganizationCategory.PLATFORM_COMMUNITY, "Circular economy waste analytics"),
    CITIZEN(OrganizationCategory.PLATFORM_COMMUNITY, "Community waste reporting"),
    NGO_REPRESENTATIVE(OrganizationCategory.PLATFORM_COMMUNITY, "Community recycling initiatives"),
    SUSTAINABILITY_CONSULTANT(OrganizationCategory.PLATFORM_COMMUNITY, "Circularity advisory");

    private final OrganizationCategory ecosystem;
    private final String description;

    RoleDefinition(OrganizationCategory ecosystem, String description) {
        this.ecosystem = ecosystem;
        this.description = description;
    }

    public OrganizationCategory getEcosystem() { return ecosystem; }
    public String getDescription() { return description; }
}
