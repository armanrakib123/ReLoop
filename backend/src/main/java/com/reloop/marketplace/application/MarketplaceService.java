package com.reloop.marketplace.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceConflictException;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.contract.domain.DigitalContract;
import com.reloop.contract.infrastructure.DigitalContractRepository;
import com.reloop.marketplace.domain.MarketplaceOffer;
import com.reloop.marketplace.domain.OfferType;
import com.reloop.marketplace.infrastructure.MarketplaceOfferRepository;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialCategory;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class MarketplaceService {

    private final WasteListingRepository listingRepo;
    private final MarketplaceOfferRepository offerRepo;
    private final DigitalContractRepository contractRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final AuditService auditService;

    public MarketplaceService(WasteListingRepository listingRepo,
                              MarketplaceOfferRepository offerRepo,
                              DigitalContractRepository contractRepo,
                              MaterialBatchEventRepository eventRepo,
                              AuditService auditService) {
        this.listingRepo = listingRepo;
        this.offerRepo = offerRepo;
        this.contractRepo = contractRepo;
        this.eventRepo = eventRepo;
        this.auditService = auditService;
    }

    public record SubmitOfferRequest(UUID listingId, OfferType offerType, BigDecimal quantityKg, BigDecimal pricePerKg, String notes) {}
    public record CounterOfferRequest(BigDecimal pricePerKg, String notes) {}

    @Transactional(readOnly = true)
    public List<WasteListing> browseMarketplace(MaterialCategory category, String city, BigDecimal maxPrice) {
        List<WasteListing> list = category != null
                ? listingRepo.findByLifecycleStateAndMaterialCategory(MaterialLifecycleState.PUBLISHED, category)
                : listingRepo.findByLifecycleStateOrderByCreatedAtDesc(MaterialLifecycleState.PUBLISHED);
        return list.stream()
                .filter(l -> city == null || city.isBlank() || (l.getCity() != null && l.getCity().equalsIgnoreCase(city)))
                .filter(l -> maxPrice == null || l.getExpectedPricePerKg().compareTo(maxPrice) <= 0)
                .toList();
    }

    @Transactional
    public MarketplaceOffer submitOffer(SubmitOfferRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID buyerOrgId = SecurityContextUtil.requireActiveOrganizationId();

        WasteListing listing = listingRepo.findById(req.listingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + req.listingId()));
        if (listing.getLifecycleState() != MaterialLifecycleState.PUBLISHED
                && listing.getLifecycleState() != MaterialLifecycleState.NEGOTIATION) {
            throw new BusinessException("Listing is not open for offers. Current state: " + listing.getLifecycleState());
        }
        if (listing.getOrganizationId().equals(buyerOrgId)) {
            throw new BusinessException("Organization cannot bid on its own waste listing");
        }
        if (req.quantityKg().compareTo(listing.getAvailableQuantityKg()) > 0) {
            throw new ResourceConflictException("Requested quantity exceeds available quantity: " + listing.getAvailableQuantityKg());
        }

        MarketplaceOffer offer = offerRepo.save(new MarketplaceOffer(
                listing.getId(), buyerOrgId, actor.userId(), req.offerType(),
                req.quantityKg(), req.pricePerKg(), req.notes()));
        auditService.record(buyerOrgId, actor.userId(), "MARKETPLACE_OFFER_SUBMITTED",
                "MarketplaceOffer", offer.getId().toString(),
                "Qty=" + req.quantityKg() + " Price=" + req.pricePerKg());
        return offer;
    }

    @Transactional
    public MarketplaceOffer counterOffer(UUID offerId, CounterOfferRequest req) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        MarketplaceOffer offer = offerRepo.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));
        WasteListing listing = listingRepo.findById(offer.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        SecurityContextUtil.assertOrganizationAccess(listing.getOrganizationId());

        offer.setOfferType(OfferType.COUNTER_OFFER);
        offer.setPricePerKg(req.pricePerKg());
        offer.setStatus("COUNTERED");
        offer.setNotes(req.notes());
        auditService.record(listing.getOrganizationId(), actor.userId(), "OFFER_COUNTERED",
                "MarketplaceOffer", offer.getId().toString(), "NewPrice=" + req.pricePerKg());
        return offerRepo.save(offer);
    }

    @Transactional
    public DigitalContract acceptOffer(UUID offerId) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        MarketplaceOffer offer = offerRepo.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));
        if (!"SUBMITTED".equals(offer.getStatus()) && !"COUNTERED".equals(offer.getStatus())) {
            throw new ResourceConflictException("Offer cannot be accepted in status: " + offer.getStatus());
        }

        // Pessimistic write lock prevents concurrent double-reservation / overselling
        WasteListing listing = listingRepo.findByIdForUpdate(offer.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        SecurityContextUtil.assertOrganizationAccess(listing.getOrganizationId());

        if (listing.getLifecycleState() != MaterialLifecycleState.PUBLISHED
                && listing.getLifecycleState() != MaterialLifecycleState.NEGOTIATION) {
            throw new ResourceConflictException("Listing is no longer available for reservation; state=" + listing.getLifecycleState());
        }
        if (offer.getQuantityKg().compareTo(listing.getAvailableQuantityKg()) > 0) {
            throw new ResourceConflictException("Insufficient available inventory to reserve " + offer.getQuantityKg() + " kg");
        }

        listing.setAvailableQuantityKg(listing.getAvailableQuantityKg().subtract(offer.getQuantityKg()));
        listing.setReservedQuantityKg(listing.getReservedQuantityKg().add(offer.getQuantityKg()));

        MaterialLifecycleState prev = listing.getLifecycleState();
        MaterialLifecycleState next = listing.getAvailableQuantityKg().compareTo(BigDecimal.ZERO) == 0
                ? MaterialLifecycleState.RESERVED
                : MaterialLifecycleState.NEGOTIATION;
        MaterialStateMachine.validateTransition(prev, next);
        listing.setLifecycleState(next);
        listingRepo.save(listing);

        offer.setStatus("ACCEPTED");
        offerRepo.save(offer);

        String contractNo = "CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        DigitalContract contract = new DigitalContract(
                contractNo, listing.getId(), listing.getOrganizationId(), offer.getBuyerOrgId(),
                offer.getQuantityKg(), offer.getPricePerKg(), listing.getCurrency(),
                "EXW_FACTORY_PICKUP", "ESCROW_ON_DELIVERY_VERIFICATION"
        );
        contract.setSellerSigned(true);
        DigitalContract savedContract = contractRepo.save(contract);

        eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                "OFFER_ACCEPTED_INVENTORY_RESERVED", prev.name(), next.name(),
                actor.userId(), "Reserved " + offer.getQuantityKg() + " kg for contract " + contractNo));
        auditService.record(listing.getOrganizationId(), actor.userId(), "OFFER_ACCEPTED",
                "DigitalContract", savedContract.getId().toString(), contractNo);
        return savedContract;
    }

    @Transactional(readOnly = true)
    public List<MarketplaceOffer> listOffersForListing(UUID listingId) {
        return offerRepo.findByListingIdOrderByCreatedAtDesc(listingId);
    }

    @Transactional(readOnly = true)
    public List<MarketplaceOffer> listMyBuyerOffers() {
        return offerRepo.findByBuyerOrgIdOrderByCreatedAtDesc(SecurityContextUtil.requireActiveOrganizationId());
    }
}
