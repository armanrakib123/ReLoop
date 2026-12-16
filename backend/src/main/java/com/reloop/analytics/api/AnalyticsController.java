package com.reloop.analytics.api;

import com.reloop.compliance.infrastructure.DisputeCaseRepository;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.digitalpassport.infrastructure.MaterialPassportRepository;
import com.reloop.finance.infrastructure.JournalEntryRepository;
import com.reloop.iot.infrastructure.IoTDeviceRepository;
import com.reloop.logistics.infrastructure.ShipmentRepository;
import com.reloop.organization.infrastructure.OrganizationRepository;
import com.reloop.sustainability.application.SustainabilityService;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final OrganizationRepository orgRepo;
    private final WasteListingRepository listingRepo;
    private final DigitalContractRepository contractRepo;
    private final ShipmentRepository shipmentRepo;
    private final MaterialPassportRepository passportRepo;
    private final DisputeCaseRepository disputeRepo;
    private final JournalEntryRepository journalRepo;
    private final IoTDeviceRepository iotRepo;
    private final SustainabilityService sustainabilityService;

    public AnalyticsController(OrganizationRepository orgRepo,
                               WasteListingRepository listingRepo,
                               DigitalContractRepository contractRepo,
                               ShipmentRepository shipmentRepo,
                               MaterialPassportRepository passportRepo,
                               DisputeCaseRepository disputeRepo,
                               JournalEntryRepository journalRepo,
                               IoTDeviceRepository iotRepo,
                               SustainabilityService sustainabilityService) {
        this.orgRepo = orgRepo;
        this.listingRepo = listingRepo;
        this.contractRepo = contractRepo;
        this.shipmentRepo = shipmentRepo;
        this.passportRepo = passportRepo;
        this.disputeRepo = disputeRepo;
        this.journalRepo = journalRepo;
        this.iotRepo = iotRepo;
        this.sustainabilityService = sustainabilityService;
    }

    public record PlatformDashboardKpis(
            long activeOrganizations,
            long totalWasteListings,
            long publishedMarketplaceListings,
            long activeContracts,
            long totalShipments,
            long issuedDigitalPassports,
            long openDisputes,
            long postedJournalEntries,
            long onlineIoTDevices,
            SustainabilityService.CircularityReport circularity
    ) {}

    @GetMapping("/dashboard")
    public PlatformDashboardKpis getDashboardKpis() {
        long openDisputes = disputeRepo.findAll().stream().filter(d -> !"RESOLVED".equals(d.getStatus())).count();
        long published = listingRepo.findByLifecycleStateOrderByCreatedAtDesc(MaterialLifecycleState.PUBLISHED).size();
        return new PlatformDashboardKpis(
                orgRepo.count(),
                listingRepo.count(),
                published,
                contractRepo.count(),
                shipmentRepo.count(),
                passportRepo.count(),
                openDisputes,
                journalRepo.count(),
                iotRepo.count(),
                sustainabilityService.computeCircularityReport()
        );
    }
}
