package com.reloop.contract.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.common.TenantAccessDeniedException;
import com.reloop.contract.domain.DigitalContract;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ContractService {

    private final DigitalContractRepository contractRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final AuditService auditService;

    public ContractService(DigitalContractRepository contractRepo,
                           WasteListingRepository listingRepo,
                           MaterialBatchEventRepository eventRepo,
                           AuditService auditService) {
        this.contractRepo = contractRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<DigitalContract> listMyContracts() {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (user.platformAdmin()) {
            return contractRepo.findAll();
        }
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();
        return contractRepo.findBySellerOrgIdOrBuyerOrgIdOrderByCreatedAtDesc(orgId, orgId);
    }

    @Transactional(readOnly = true)
    public DigitalContract getContract(UUID id) {
        DigitalContract c = contractRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        if (!user.platformAdmin()
                && !c.getSellerOrgId().equals(user.activeOrganizationId())
                && !c.getBuyerOrgId().equals(user.activeOrganizationId())) {
            throw new TenantAccessDeniedException("Not authorized to view contract " + id);
        }
        return c;
    }

    @Transactional
    public DigitalContract signContract(UUID contractId) {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        DigitalContract contract = getContract(contractId);
        if ("CANCELLED".equals(contract.getStatus())) {
            throw new BusinessException("Cannot sign a cancelled contract");
        }
        if (contract.getSellerOrgId().equals(user.activeOrganizationId())) {
            contract.setSellerSigned(true);
        } else if (contract.getBuyerOrgId().equals(user.activeOrganizationId())) {
            contract.setBuyerSigned(true);
        } else if (!user.platformAdmin()) {
            throw new TenantAccessDeniedException("Only seller or buyer organization can sign contract");
        }

        if (contract.isSellerSigned() && contract.isBuyerSigned()) {
            contract.setStatus("ACTIVE_SIGNED");
            WasteListing listing = listingRepo.findById(contract.getListingId()).orElse(null);
            if (listing != null && (listing.getLifecycleState() == MaterialLifecycleState.RESERVED
                    || listing.getLifecycleState() == MaterialLifecycleState.PUBLISHED
                    || listing.getLifecycleState() == MaterialLifecycleState.NEGOTIATION)) {
                MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.CONTRACTED);
                String prev = listing.getLifecycleState().name();
                listing.setLifecycleState(MaterialLifecycleState.CONTRACTED);
                listingRepo.save(listing);
                eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                        "CONTRACT_SIGNED", prev, MaterialLifecycleState.CONTRACTED.name(),
                        user.userId(), "Contract " + contract.getContractNumber() + " signed by both parties"));
            }
        }
        auditService.record(user.activeOrganizationId(), user.userId(), "CONTRACT_SIGNED",
                "DigitalContract", contract.getId().toString(), contract.getContractNumber());
        return contractRepo.save(contract);
    }

    @Transactional
    public DigitalContract cancelContract(UUID contractId, String reason) {
        CurrentUser user = SecurityContextUtil.requireCurrentUser();
        DigitalContract contract = getContract(contractId);
        if ("COMPLETED".equals(contract.getStatus()) || "CANCELLED".equals(contract.getStatus())) {
            throw new BusinessException("Contract cannot be cancelled in state: " + contract.getStatus());
        }
        contract.setStatus("CANCELLED");
        contractRepo.save(contract);

        WasteListing listing = listingRepo.findByIdForUpdate(contract.getListingId()).orElse(null);
        if (listing != null) {
            listing.setAvailableQuantityKg(listing.getAvailableQuantityKg().add(contract.getAgreedQuantityKg()));
            listing.setReservedQuantityKg(listing.getReservedQuantityKg().subtract(contract.getAgreedQuantityKg()).max(java.math.BigDecimal.ZERO));
            String prev = listing.getLifecycleState().name();
            if (listing.getLifecycleState() == MaterialLifecycleState.RESERVED
                    || listing.getLifecycleState() == MaterialLifecycleState.CONTRACTED) {
                MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.PUBLISHED);
                listing.setLifecycleState(MaterialLifecycleState.PUBLISHED);
            }
            listingRepo.save(listing);
            eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                    "CONTRACT_CANCELLED_INVENTORY_RELEASED", prev, listing.getLifecycleState().name(),
                    user.userId(), reason != null ? reason : "Contract cancelled; reservation released"));
        }
        auditService.record(user.activeOrganizationId(), user.userId(), "CONTRACT_CANCELLED",
                "DigitalContract", contract.getId().toString(), reason);
        return contract;
    }
}
