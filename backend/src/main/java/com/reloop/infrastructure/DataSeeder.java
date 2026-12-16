package com.reloop.infrastructure;

import com.reloop.compliance.domain.EnvironmentalPermit;
import com.reloop.compliance.infrastructure.EnvironmentalPermitRepository;
import com.reloop.contract.domain.DigitalContract;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.digitalpassport.domain.MaterialPassport;
import com.reloop.digitalpassport.infrastructure.MaterialPassportRepository;
import com.reloop.finance.application.FinanceService;
import com.reloop.identity.domain.OrganizationMembership;
import com.reloop.identity.domain.RoleDefinition;
import com.reloop.identity.domain.UserAccount;
import com.reloop.identity.infrastructure.OrganizationMembershipRepository;
import com.reloop.identity.infrastructure.UserAccountRepository;
import com.reloop.iot.domain.IoTDevice;
import com.reloop.iot.domain.SensorReading;
import com.reloop.iot.infrastructure.IoTDeviceRepository;
import com.reloop.iot.infrastructure.SensorReadingRepository;
import com.reloop.logistics.domain.Shipment;
import com.reloop.logistics.domain.WeighbridgeRecord;
import com.reloop.logistics.infrastructure.ShipmentRepository;
import com.reloop.logistics.infrastructure.WeighbridgeRecordRepository;
import com.reloop.marketplace.domain.MarketplaceOffer;
import com.reloop.marketplace.domain.OfferType;
import com.reloop.marketplace.infrastructure.MarketplaceOfferRepository;
import com.reloop.organization.domain.Branch;
import com.reloop.organization.domain.Organization;
import com.reloop.organization.domain.OrganizationCategory;
import com.reloop.organization.infrastructure.BranchRepository;
import com.reloop.organization.infrastructure.OrganizationRepository;
import com.reloop.quality.domain.InspectionRequest;
import com.reloop.quality.infrastructure.InspectionRepository;
import com.reloop.recycling.domain.BatchGenealogyEdge;
import com.reloop.recycling.domain.ProcessingBatch;
import com.reloop.recycling.infrastructure.BatchGenealogyRepository;
import com.reloop.recycling.infrastructure.ProcessingBatchRepository;
import com.reloop.waste.domain.*;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import com.reloop.workflow.domain.ApprovalStep;
import com.reloop.workflow.domain.ApprovalWorkflowInstance;
import com.reloop.workflow.infrastructure.ApprovalStepRepository;
import com.reloop.workflow.infrastructure.ApprovalWorkflowRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OrganizationRepository orgRepo;
    private final BranchRepository branchRepo;
    private final UserAccountRepository userRepo;
    private final OrganizationMembershipRepository membershipRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final ApprovalWorkflowRepository workflowRepo;
    private final ApprovalStepRepository stepRepo;
    private final InspectionRepository inspectionRepo;
    private final MarketplaceOfferRepository offerRepo;
    private final DigitalContractRepository contractRepo;
    private final ShipmentRepository shipmentRepo;
    private final WeighbridgeRecordRepository weighbridgeRepo;
    private final ProcessingBatchRepository processingRepo;
    private final BatchGenealogyRepository genealogyRepo;
    private final MaterialPassportRepository passportRepo;
    private final FinanceService financeService;
    private final EnvironmentalPermitRepository permitRepo;
    private final IoTDeviceRepository iotDeviceRepo;
    private final SensorReadingRepository sensorReadingRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(OrganizationRepository orgRepo,
                      BranchRepository branchRepo,
                      UserAccountRepository userRepo,
                      OrganizationMembershipRepository membershipRepo,
                      WasteListingRepository listingRepo,
                      MaterialBatchEventRepository eventRepo,
                      ApprovalWorkflowRepository workflowRepo,
                      ApprovalStepRepository stepRepo,
                      InspectionRepository inspectionRepo,
                      MarketplaceOfferRepository offerRepo,
                      DigitalContractRepository contractRepo,
                      ShipmentRepository shipmentRepo,
                      WeighbridgeRecordRepository weighbridgeRepo,
                      ProcessingBatchRepository processingRepo,
                      BatchGenealogyRepository genealogyRepo,
                      MaterialPassportRepository passportRepo,
                      FinanceService financeService,
                      EnvironmentalPermitRepository permitRepo,
                      IoTDeviceRepository iotDeviceRepo,
                      SensorReadingRepository sensorReadingRepo,
                      PasswordEncoder passwordEncoder) {
        this.orgRepo = orgRepo;
        this.branchRepo = branchRepo;
        this.userRepo = userRepo;
        this.membershipRepo = membershipRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.workflowRepo = workflowRepo;
        this.stepRepo = stepRepo;
        this.inspectionRepo = inspectionRepo;
        this.offerRepo = offerRepo;
        this.contractRepo = contractRepo;
        this.shipmentRepo = shipmentRepo;
        this.weighbridgeRepo = weighbridgeRepo;
        this.processingRepo = processingRepo;
        this.genealogyRepo = genealogyRepo;
        this.passportRepo = passportRepo;
        this.financeService = financeService;
        this.permitRepo = permitRepo;
        this.iotDeviceRepo = iotDeviceRepo;
        this.sensorReadingRepo = sensorReadingRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (orgRepo.count() > 0) return;

        // 1. Organizations across all 6 Ecosystems
        Organization dhakaKnit = new Organization("DKT-BD", "Dhaka Knitwear & Textiles Ltd.",
                OrganizationCategory.WASTE_GENERATOR, "BD-IND-2021-8841", "BD", "Dhaka", 23.8103, 90.4125);
        dhakaKnit.setVerificationStatus("VERIFIED");
        dhakaKnit.setTrustScore(new BigDecimal("94.50"));
        dhakaKnit = orgRepo.save(dhakaKnit);

        Organization ecoPoly = new Organization("ECP-BD", "EcoPoly Recycling Industries",
                OrganizationCategory.BUYER_RECYCLER, "BD-REC-2022-4410", "BD", "Gazipur", 23.9999, 90.4203);
        ecoPoly.setVerificationStatus("VERIFIED");
        ecoPoly.setTrustScore(new BigDecimal("92.00"));
        ecoPoly = orgRepo.save(ecoPoly);

        Organization greenHaul = new Organization("GHL-BD", "GreenHaul Industrial Logistics",
                OrganizationCategory.LOGISTICS, "BD-LOG-2023-1120", "BD", "Narayanganj", 23.6238, 90.5000);
        greenHaul.setVerificationStatus("VERIFIED");
        greenHaul.setTrustScore(new BigDecimal("90.50"));
        greenHaul = orgRepo.save(greenHaul);

        Organization sgsLab = new Organization("SGS-BD", "SGS Circular Quality & Lab BD",
                OrganizationCategory.VERIFICATION_COMPLIANCE, "BD-LAB-2020-0092", "BD", "Dhaka", 23.7925, 90.4078);
        sgsLab.setVerificationStatus("VERIFIED");
        sgsLab.setTrustScore(new BigDecimal("98.00"));
        sgsLab = orgRepo.save(sgsLab);

        Organization bracFinance = new Organization("BRAC-FIN", "BRAC Circular Trade Finance",
                OrganizationCategory.FINANCIAL_COMMERCIAL, "BD-FIN-2019-7731", "BD", "Dhaka", 23.7808, 90.4161);
        bracFinance.setVerificationStatus("VERIFIED");
        bracFinance.setTrustScore(new BigDecimal("97.50"));
        bracFinance = orgRepo.save(bracFinance);

        Organization reloopGov = new Organization("RELOOP-GOV", "ReLoop Global Governance",
                OrganizationCategory.PLATFORM_COMMUNITY, "GLOBAL-PLATFORM-01", "BD", "Dhaka", 23.8103, 90.4125);
        reloopGov.setVerificationStatus("VERIFIED");
        reloopGov.setTrustScore(new BigDecimal("99.90"));
        reloopGov = orgRepo.save(reloopGov);

        // Branches
        branchRepo.save(new Branch(dhakaKnit.getId(), "Savar Export Knit Unit-2", "FACTORY", "Dhaka", "EPZ Road, Savar", 23.95, 90.28));
        branchRepo.save(new Branch(ecoPoly.getId(), "Gazipur Polymer & Fiber Plant", "RECYCLING_PLANT", "Gazipur", "BSCIC Industrial Area", 24.00, 90.42));

        // 2. Users & Multi-Org Memberships
        String pwHash = passwordEncoder.encode("Password123!");
        UserAccount admin = userRepo.save(new UserAccount("admin@reloop.io", "+8801700000001", "ReLoop Platform Admin", pwHash));
        UserAccount rahman = userRepo.save(new UserAccount("rahman@dhakaknit.bd", "+8801700000002", "Tariqur Rahman (Multi-Org)", pwHash));
        UserAccount buyer = userRepo.save(new UserAccount("buyer@ecopoly.bd", "+8801700000003", "Nusrat Jahan (Recycler)", pwHash));
        UserAccount inspector = userRepo.save(new UserAccount("inspector@sgslab.bd", "+8801700000004", "Dr. Kamal Hossain (Lab/Inspector)", pwHash));
        UserAccount dispatcher = userRepo.save(new UserAccount("dispatch@greenhaul.bd", "+8801700000005", "Mahmudul Hasan (Logistics)", pwHash));
        UserAccount regulator = userRepo.save(new UserAccount("regulator@doe.gov.bd", "+8801700000006", "Farhana Yasmin (Regulator)", pwHash));
        UserAccount financeOfficer = userRepo.save(new UserAccount("finance@bracbank.bd", "+8801700000007", "Sajid Karim (Trade Finance)", pwHash));

        membershipRepo.save(new OrganizationMembership(admin.getId(), reloopGov.getId(), RoleDefinition.PLATFORM_SUPER_ADMIN.name(), "Global Ops"));

        // Multi-Org User: Tariqur Rahman belongs to BOTH Dhaka Knitwear AND EcoPoly Recycling!
        membershipRepo.save(new OrganizationMembership(rahman.getId(), dhakaKnit.getId(), RoleDefinition.FACTORY_MANAGER.name(), "Production"));
        membershipRepo.save(new OrganizationMembership(rahman.getId(), dhakaKnit.getId(), RoleDefinition.WASTE_MANAGER.name(), "Circularity"));
        membershipRepo.save(new OrganizationMembership(rahman.getId(), dhakaKnit.getId(), RoleDefinition.ORGANIZATION_OWNER.name(), "Executive"));
        membershipRepo.save(new OrganizationMembership(rahman.getId(), ecoPoly.getId(), RoleDefinition.SUSTAINABILITY_MANAGER.name(), "Advisory"));

        membershipRepo.save(new OrganizationMembership(buyer.getId(), ecoPoly.getId(), RoleDefinition.BUYER.name(), "Procurement"));
        membershipRepo.save(new OrganizationMembership(buyer.getId(), ecoPoly.getId(), RoleDefinition.RECYCLER.name(), "Plant Ops"));
        membershipRepo.save(new OrganizationMembership(buyer.getId(), ecoPoly.getId(), RoleDefinition.RECYCLING_PLANT_MANAGER.name(), "Plant Ops"));

        membershipRepo.save(new OrganizationMembership(inspector.getId(), sgsLab.getId(), RoleDefinition.INDEPENDENT_INSPECTOR.name(), "Field QC"));
        membershipRepo.save(new OrganizationMembership(inspector.getId(), sgsLab.getId(), RoleDefinition.LAB_TECHNICIAN.name(), "Polymer & Textile Lab"));

        membershipRepo.save(new OrganizationMembership(dispatcher.getId(), greenHaul.getId(), RoleDefinition.DISPATCHER.name(), "Dispatch"));
        membershipRepo.save(new OrganizationMembership(dispatcher.getId(), greenHaul.getId(), RoleDefinition.WEIGHBRIDGE_OPERATOR.name(), "Weighbridge"));

        membershipRepo.save(new OrganizationMembership(regulator.getId(), sgsLab.getId(), RoleDefinition.GOVERNMENT_REGULATOR.name(), "DoE Compliance"));
        membershipRepo.save(new OrganizationMembership(financeOfficer.getId(), bracFinance.getId(), RoleDefinition.BANK_REPRESENTATIVE.name(), "Escrow Settlement"));

        // 3. Waste Listings
        WasteListing cottonPublished = new WasteListing(
                dhakaKnit.getId(), "WL-TEX-2026-01",
                "100% Combed Cotton Knit Cutting Scraps (White/Melange)",
                "Clean pre-consumer cutting table jersey scraps bundled in 250kg compressed bales. Zero synthetic blend.",
                MaterialCategory.TEXTILE_SCRAP, "GRADE_A", HazardLevel.LOW,
                new BigDecimal("10000.000"), new BigDecimal("68.00"), "BDT",
                "Dhaka", 23.9500, 90.2800, true, rahman.getId());
        cottonPublished.setLifecycleState(MaterialLifecycleState.PUBLISHED);
        cottonPublished.setQualityApproved(true);
        cottonPublished.setWorkflowApproved(true);
        cottonPublished.setAiSuggestedRoute("Mechanical Shredding -> Recycled Cotton/Poly Fiber Spinning");
        cottonPublished = listingRepo.save(cottonPublished);
        eventRepo.save(new MaterialBatchEvent(dhakaKnit.getId(), cottonPublished.getId(),
                "LISTING_PUBLISHED", "VERIFIED", "PUBLISHED", rahman.getId(), "Verified pre-consumer cotton scrap stream"));

        WasteListing hdpePublished = new WasteListing(
                dhakaKnit.getId(), "WL-HDPE-2026-02",
                "Post-Industrial HDPE Packaging & Cone Trim Scrap",
                "Sorted high-density polyethylene yarn cones and industrial strapping, washed and baled.",
                MaterialCategory.PLASTIC_HDPE, "GRADE_A", HazardLevel.LOW,
                new BigDecimal("15000.000"), new BigDecimal("82.00"), "BDT",
                "Gazipur", 23.9800, 90.3800, true, rahman.getId());
        hdpePublished.setLifecycleState(MaterialLifecycleState.PUBLISHED);
        hdpePublished.setQualityApproved(true);
        hdpePublished.setWorkflowApproved(true);
        hdpePublished.setAiSuggestedRoute("Sorting -> Hot Wash -> Extrusion Pelletizing");
        hdpePublished = listingRepo.save(hdpePublished);

        WasteListing aluPublished = new WasteListing(
                dhakaKnit.getId(), "WL-ALU-2026-03",
                "6061 Aluminum Loom Frame & CNC Turning Scrap",
                "Clean dry aluminum alloy turnings from textile loom maintenance workshop.",
                MaterialCategory.METAL_ALUMINUM, "GRADE_B", HazardLevel.MODERATE,
                new BigDecimal("4500.000"), new BigDecimal("215.00"), "BDT",
                "Dhaka", 23.8200, 90.4100, false, rahman.getId());
        aluPublished.setLifecycleState(MaterialLifecycleState.PUBLISHED);
        aluPublished.setQualityApproved(true);
        aluPublished.setWorkflowApproved(true);
        aluPublished.setAiSuggestedRoute("Magnetic Separation -> Smelting & Billet Casting");
        aluPublished = listingRepo.save(aluPublished);

        // Hazardous material awaiting multi-level approval workflow
        WasteListing solventPending = new WasteListing(
                dhakaKnit.getId(), "WL-CHM-2026-04",
                "Spent Dye-House Solvent & Silicone Emulsion Drums",
                "Sealed 200L steel drums requiring Safety Officer, Environmental Officer, and Independent Lab clearance.",
                MaterialCategory.CHEMICAL_SOLVENT, "INDUSTRIAL_HAZ", HazardLevel.HAZARDOUS_RESTRICTED,
                new BigDecimal("2200.000"), new BigDecimal("45.00"), "BDT",
                "Dhaka", 23.9500, 90.2800, false, rahman.getId());
        solventPending.setLifecycleState(MaterialLifecycleState.VERIFICATION_PENDING);
        solventPending.setAiSuggestedRoute("Vacuum Distillation -> Hazardous Compliance Recovery");
        solventPending = listingRepo.save(solventPending);

        ApprovalWorkflowInstance wf = workflowRepo.save(new ApprovalWorkflowInstance(
                dhakaKnit.getId(), "WASTE_LISTING", solventPending.getId(), "HAZARDOUS_MULTI_LEVEL_APPROVAL"));
        Instant sla = Instant.now().plus(48, ChronoUnit.HOURS);
        stepRepo.save(new ApprovalStep(wf.getId(), 1, RoleDefinition.WASTE_MANAGER.name(), sla));
        stepRepo.save(new ApprovalStep(wf.getId(), 2, RoleDefinition.SAFETY_OFFICER.name(), sla));
        stepRepo.save(new ApprovalStep(wf.getId(), 3, RoleDefinition.ENVIRONMENTAL_OFFICER.name(), sla));
        stepRepo.save(new ApprovalStep(wf.getId(), 4, RoleDefinition.INDEPENDENT_INSPECTOR.name(), sla));

        InspectionRequest insp = new InspectionRequest(dhakaKnit.getId(), solventPending.getId(), true, "Hazardous flashpoint & moisture lab test");
        insp.setInspectorId(inspector.getId());
        insp.setContaminationPct(new BigDecimal("4.20"));
        insp.setMoisturePct(new BigDecimal("1.80"));
        insp.setAssignedGrade("HAZ_CLASS_3");
        insp.setLabReportRef("SGS-LAB-2026-991");
        insp.setStatus("RESULTS_SUBMITTED");
        inspectionRepo.save(insp);

        // Marketplace Offer on Cotton Listing
        offerRepo.save(new MarketplaceOffer(cottonPublished.getId(), ecoPoly.getId(), buyer.getId(),
                OfferType.BUYER_OFFER, new BigDecimal("5000.000"), new BigDecimal("66.50"),
                "Ready for weekly recurring pickup from Savar unit"));

        // 4. End-to-End Completed & Certified Circular Flow Example
        WasteListing certifiedListing = new WasteListing(
                dhakaKnit.getId(), "WL-TEX-2026-00",
                "Cotton-Polyester Ring-Spun Yarn Cone Waste",
                "Completed circular transaction from Dhaka Knitwear -> EcoPoly -> Recycled Fiber.",
                MaterialCategory.TEXTILE_SCRAP, "GRADE_A", HazardLevel.LOW,
                new BigDecimal("8000.000"), new BigDecimal("70.00"), "BDT",
                "Dhaka", 23.9500, 90.2800, false, rahman.getId());
        certifiedListing.setAvailableQuantityKg(BigDecimal.ZERO);
        certifiedListing.setReservedQuantityKg(new BigDecimal("8000.000"));
        certifiedListing.setQualityApproved(true);
        certifiedListing.setWorkflowApproved(true);
        certifiedListing.setLifecycleState(MaterialLifecycleState.CERTIFIED);
        certifiedListing.setAiSuggestedRoute("Mechanical Shredding -> Recycled Cotton/Poly Fiber Spinning");
        certifiedListing = listingRepo.save(certifiedListing);

        DigitalContract settledContract = new DigitalContract(
                "CNT-2026-0001", certifiedListing.getId(), dhakaKnit.getId(), ecoPoly.getId(),
                new BigDecimal("8000.000"), new BigDecimal("70.00"), "BDT",
                "EXW_SAVAR_GATE", "ESCROW_RELEASE_ON_WEIGHBRIDGE");
        settledContract.setSellerSigned(true);
        settledContract.setBuyerSigned(true);
        settledContract.setStatus("COMPLETED");
        settledContract = contractRepo.save(settledContract);

        Shipment completedShip = new Shipment("SHP-2026-0001", settledContract.getId(), greenHaul.getId());
        completedShip.setVehiclePlate("DHAKA-METRO-TA-14-8821");
        completedShip.setDriverName("Md. Karim Uddin");
        completedShip.setDriverPhone("+8801811223344");
        completedShip.setOriginWeightKg(new BigDecimal("8000.000"));
        completedShip.setDestinationWeightKg(new BigDecimal("7980.000"));
        completedShip.setDiscrepancyKg(new BigDecimal("20.000"));
        completedShip.setStatus("DELIVERED");
        completedShip.setDispatchedAt(Instant.now().minus(3, ChronoUnit.DAYS));
        completedShip.setDeliveredAt(Instant.now().minus(2, ChronoUnit.DAYS));
        completedShip = shipmentRepo.save(completedShip);

        weighbridgeRepo.save(new WeighbridgeRecord(completedShip.getId(), "ORIGIN", "WB-ORG-0001",
                new BigDecimal("14200.000"), new BigDecimal("6200.000"), dispatcher.getId()));
        weighbridgeRepo.save(new WeighbridgeRecord(completedShip.getId(), "DESTINATION", "WB-DST-0001",
                new BigDecimal("14180.000"), new BigDecimal("6200.000"), dispatcher.getId()));

        ProcessingBatch batch = processingRepo.save(new ProcessingBatch(
                ecoPoly.getId(), "RCB-TEX-001", "Recycled Carded Cotton-Poly Fiber Bale",
                new BigDecimal("8000.000"), new BigDecimal("6000.000"),
                new BigDecimal("1200.000"), new BigDecimal("800.000"),
                new BigDecimal("2720.00")
        ));
        genealogyRepo.save(new BatchGenealogyEdge(certifiedListing.getId(), batch.getId(), new BigDecimal("8000.000"), "RECYCLE"));

        passportRepo.save(new MaterialPassport(
                "DPP-BD-TEX-2026", batch.getId(), certifiedListing.getId(), sgsLab.getId(),
                "Recycled Carded Cotton-Poly Fiber Bale (75% Yield)",
                "Origin: Dhaka Knitwear Savar Unit -> Transport: GreenHaul -> Recycled: EcoPoly Gazipur Plant -> Verified: SGS BD",
                new BigDecimal("21600.000")
        ));

        // Double-entry settlement for CNT-2026-0001 (560,000 BDT)
        financeService.postBalancedEntry(
                "SETTLE-CNT-2026-0001",
                "Escrow settlement for CNT-2026-0001 (560,000 BDT)",
                null,
                List.of(
                        new FinanceService.LineDraft("ESCROW_CLEARING", new BigDecimal("560000.00"), BigDecimal.ZERO),
                        new FinanceService.LineDraft("SELLER_PAYABLE", BigDecimal.ZERO, new BigDecimal("527360.00")),
                        new FinanceService.LineDraft("PLATFORM_REVENUE", BigDecimal.ZERO, new BigDecimal("16800.00")),
                        new FinanceService.LineDraft("TAX_VAT_PAYABLE", BigDecimal.ZERO, new BigDecimal("840.00")),
                        new FinanceService.LineDraft("LOGISTICS_PAYABLE", BigDecimal.ZERO, new BigDecimal("15000.00"))
                )
        );

        // 5. Permits & IoT Devices
        permitRepo.save(new EnvironmentalPermit(dhakaKnit.getId(), "DOE-BD-ECC-2026-104", "ISO_14001", "Bangladesh DoE", LocalDate.now().plusYears(2)));
        permitRepo.save(new EnvironmentalPermit(ecoPoly.getId(), "DOE-BD-REC-2026-552", "RECYCLING_FACILITY", "Bangladesh DoE", LocalDate.now().plusYears(3)));

        IoTDevice wbDevice = iotDeviceRepo.save(new IoTDevice(dhakaKnit.getId(), "IOT-WB-SAVAR-01", "WEIGHBRIDGE", "Savar Gate 1", 50000.0));
        IoTDevice tempDevice = iotDeviceRepo.save(new IoTDevice(ecoPoly.getId(), "IOT-TH-GAZIPUR-02", "TEMP_HUMIDITY_SENSOR", "Polymer Silo B", 45.0));
        sensorReadingRepo.save(new SensorReading(wbDevice.getId(), "gross_weight_kg", 14200.0, "kg", false));
        sensorReadingRepo.save(new SensorReading(tempDevice.getId(), "ambient_temp_c", 31.4, "C", false));
    }
}
