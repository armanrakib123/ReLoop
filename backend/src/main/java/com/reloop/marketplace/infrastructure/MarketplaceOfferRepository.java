package com.reloop.marketplace.infrastructure;

import com.reloop.marketplace.domain.MarketplaceOffer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MarketplaceOfferRepository extends JpaRepository<MarketplaceOffer, UUID> {
    List<MarketplaceOffer> findByListingIdOrderByCreatedAtDesc(UUID listingId);
    List<MarketplaceOffer> findByBuyerOrgIdOrderByCreatedAtDesc(UUID buyerOrgId);
}
