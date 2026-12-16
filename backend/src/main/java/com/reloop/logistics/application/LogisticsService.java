package com.reloop.logistics.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.compliance.application.ComplianceService;
import com.reloop.contract.domain.DigitalContract;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.logistics.domain.Shipment;
import com.reloop.logistics.domain.WeighbridgeRecord;
import com.reloop.logistics.infrastructure.ShipmentRepository;
import com.reloop.logistics.infrastructure.WeighbridgeRecordRepository;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LogisticsService {

    private final ShipmentRepository shipmentRepo;
    private final WeighbridgeRecordRepository weighbridgeRepo;
    private final DigitalContractRepository contractRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final ComplianceService complianceService;
    private final AuditService auditService;
    private final double tolerancePct;

    public LogisticsService(ShipmentRepository shipmentRepo,
                            WeighbridgeRecordRepository weighbridgeRepo,
                            DigitalContractRepository contractRepo,
                            WasteListingRepository listingRepo,
                            MaterialBatchEventRepository eventRepo,
                            ComplianceService complianceService,
                            AuditService auditService,
                            @Value("${reloop.logistics.weight-discrepancy-tolerance-pct:2.0}") double tolerancePct) {
        this.shipmentRepo = shipmentRepo;
        this.weighbridgeRepo = weighbridgeRepo;
        this.contractRepo = contractRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.complianceService = complianceService;
        this.auditService = auditService;
        this.tolerancePct = tolerancePct;
    }

    public record CreateShipmentDto(UUID contractId, UUID logisticsOrgId) {}
    public record AssignDriverDto(String vehiclePlate, String driverName, String driverPhone) {}
    public record DispatchDto(BigDecimal grossWeightKg, BigDecimal tareWeightKg, String proofOfPickupRef) {}
    public record LocationDto(Double lat, Double lng) {}
    public record DeliverDto(BigDecimal grossWeightKg, BigDecimal tareWeightKg, String proofOfDeliveryRef) {}

    @Transactional
    public Shipment createShipment(CreateShipmentDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        DigitalContract contract = contractRepo.findById(dto.contractId())
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + dto.contractId()));
        if (!"ACTIVE_SIGNED".equals(contract.getStatus())) {
            throw new BusinessException("Contract must be ACTIVE_SIGNED before creating shipment");
        }
        String code = "SHP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Shipment shipment = shipmentRepo.save(new Shipment(code, contract.getId(),
                dto.logisticsOrgId() != null ? dto.logisticsOrgId() : actor.activeOrganizationId()));
        auditService.record(actor.activeOrganizationId(), actor.userId(), "SHIPMENT_CREATED",
                "Shipment", shipment.getId().toString(), code);
        return shipment;
    }

    @Transactional
    public Shipment assignDriver(UUID shipmentId, AssignDriverDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        Shipment s = getShipment(shipmentId);
        s.setVehiclePlate(dto.vehiclePlate());
        s.setDriverName(dto.driverName());
        s.setDriverPhone(dto.driverPhone());
        s.setStatus("DRIVER_ASSIGNED");
        updateListingState(s.getContractId(), MaterialLifecycleState.PICKUP_SCHEDULED,
                actor.userId(), "Driver " + dto.driverName() + " (" + dto.vehiclePlate() + ") assigned");
        return shipmentRepo.save(s);
    }

    @Transactional
    public Shipment dispatch(UUID shipmentId, DispatchDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        Shipment s = getShipment(shipmentId);
        String slipNo = "WB-ORG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        WeighbridgeRecord wb = weighbridgeRepo.save(new WeighbridgeRecord(
                s.getId(), "ORIGIN", slipNo, dto.grossWeightKg(), dto.tareWeightKg(), actor.userId()));

        s.setOriginWeightKg(wb.getNetWeightKg());
        s.setProofOfPickupRef(dto.proofOfPickupRef());
        s.setStatus("IN_TRANSIT");
        s.setDispatchedAt(Instant.now());
        updateListingState(s.getContractId(), MaterialLifecycleState.IN_TRANSIT,
                actor.userId(), "Dispatched with origin net weight " + wb.getNetWeightKg() + " kg");
        return shipmentRepo.save(s);
    }

    @Transactional
    public Shipment updateLocation(UUID shipmentId, LocationDto dto) {
        Shipment s = getShipment(shipmentId);
        s.setCurrentLat(dto.lat());
        s.setCurrentLng(dto.lng());
        return shipmentRepo.save(s);
    }

    @Transactional
    public Shipment deliver(UUID shipmentId, DeliverDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        Shipment s = getShipment(shipmentId);
        String slipNo = "WB-DST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        WeighbridgeRecord wb = weighbridgeRepo.save(new WeighbridgeRecord(
                s.getId(), "DESTINATION", slipNo, dto.grossWeightKg(), dto.tareWeightKg(), actor.userId()));

        BigDecimal destNet = wb.getNetWeightKg();
        s.setDestinationWeightKg(destNet);
        s.setProofOfDeliveryRef(dto.proofOfDeliveryRef());
        s.setDeliveredAt(Instant.now());

        boolean discrepancyDetected = false;
        if (s.getOriginWeightKg() != null && s.getOriginWeightKg().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal diff = s.getOriginWeightKg().subtract(destNet).abs();
            s.setDiscrepancyKg(diff);
            double variancePct = diff.divide(s.getOriginWeightKg(), 4, RoundingMode.HALF_UP).doubleValue() * 100.0;
            if (variancePct > tolerancePct) {
                discrepancyDetected = true;
            }
        }

        if (discrepancyDetected) {
            s.setStatus("WEIGHT_DISPUTED");
            updateListingState(s.getContractId(), MaterialLifecycleState.DISPUTED, actor.userId(),
                    "Weighbridge discrepancy detected: origin=" + s.getOriginWeightKg() + "kg vs dest=" + destNet + "kg");
            complianceService.openSystemDispute(actor.activeOrganizationId(), s.getId(), s.getContractId(),
                    "WEIGHT_DISPUTE",
                    "Automated weighbridge discrepancy alert on shipment " + s.getShipmentCode()
                            + ": origin=" + s.getOriginWeightKg() + " kg, destination=" + destNet
                            + " kg, diff=" + s.getDiscrepancyKg() + " kg");
        } else {
            s.setStatus("DELIVERED");
            updateListingState(s.getContractId(), MaterialLifecycleState.DELIVERED, actor.userId(),
                    "Delivered & weight verified: " + destNet + " kg");
        }
        return shipmentRepo.save(s);
    }

    @Transactional(readOnly = true)
    public List<Shipment> listAll() {
        return shipmentRepo.findAll();
    }

    @Transactional(readOnly = true)
    public List<WeighbridgeRecord> getWeighbridgeRecords(UUID shipmentId) {
        return weighbridgeRepo.findByShipmentIdOrderByRecordedAtAsc(shipmentId);
    }

    private Shipment getShipment(UUID id) {
        return shipmentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + id));
    }

    private void updateListingState(UUID contractId, MaterialLifecycleState targetState, UUID actorId, String reason) {
        DigitalContract contract = contractRepo.findById(contractId).orElse(null);
        if (contract == null) return;
        WasteListing listing = listingRepo.findById(contract.getListingId()).orElse(null);
        if (listing == null || listing.getLifecycleState() == targetState) return;
        MaterialStateMachine.validateTransition(listing.getLifecycleState(), targetState);
        String prev = listing.getLifecycleState().name();
        listing.setLifecycleState(targetState);
        listingRepo.save(listing);
        eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                "LOGISTICS_" + targetState.name(), prev, targetState.name(), actorId, reason));
    }
}
