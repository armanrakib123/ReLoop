package com.reloop.marketplace.api;

import com.reloop.contract.domain.DigitalContract;
import com.reloop.marketplace.application.MarketplaceService;
import com.reloop.marketplace.application.SmartMatchingEngine;
import com.reloop.marketplace.domain.MarketplaceOffer;
import com.reloop.waste.domain.MaterialCategory;
import com.reloop.waste.domain.WasteListing;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/marketplace")
public class MarketplaceController {

    private final MarketplaceService marketplaceService;
    private final SmartMatchingEngine matchingEngine;

    public MarketplaceController(MarketplaceService marketplaceService, SmartMatchingEngine matchingEngine) {
        this.marketplaceService = marketplaceService;
        this.matchingEngine = matchingEngine;
    }

    @GetMapping("/listings")
    public List<WasteListing> browse(
            @RequestParam(required = false) MaterialCategory category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return marketplaceService.browseMarketplace(category, city, maxPrice);
    }

    @PostMapping("/match")
    public List<SmartMatchingEngine.MatchResult> smartMatch(@RequestBody SmartMatchingEngine.MatchCriteria criteria) {
        return matchingEngine.findBestMatches(criteria);
    }

    @PostMapping("/offers")
    public MarketplaceOffer submitOffer(@RequestBody MarketplaceService.SubmitOfferRequest req) {
        return marketplaceService.submitOffer(req);
    }

    @GetMapping("/listings/{listingId}/offers")
    public List<MarketplaceOffer> listOffers(@PathVariable UUID listingId) {
        return marketplaceService.listOffersForListing(listingId);
    }

    @GetMapping("/my-offers")
    public List<MarketplaceOffer> myOffers() {
        return marketplaceService.listMyBuyerOffers();
    }

    @PostMapping("/offers/{offerId}/counter")
    public MarketplaceOffer counter(@PathVariable UUID offerId, @RequestBody MarketplaceService.CounterOfferRequest req) {
        return marketplaceService.counterOffer(offerId, req);
    }

    @PostMapping("/offers/{offerId}/accept")
    public DigitalContract accept(@PathVariable UUID offerId) {
        return marketplaceService.acceptOffer(offerId);
    }
}
