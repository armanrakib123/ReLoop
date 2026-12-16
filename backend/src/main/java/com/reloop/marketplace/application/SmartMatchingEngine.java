package com.reloop.marketplace.application;

import com.reloop.organization.domain.Organization;
import com.reloop.organization.infrastructure.OrganizationRepository;
import com.reloop.waste.domain.MaterialCategory;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class SmartMatchingEngine {

    private final WasteListingRepository listingRepo;
    private final OrganizationRepository orgRepo;

    public SmartMatchingEngine(WasteListingRepository listingRepo, OrganizationRepository orgRepo) {
        this.listingRepo = listingRepo;
        this.orgRepo = orgRepo;
    }

    public record MatchCriteria(
            MaterialCategory desiredCategory,
            String preferredGrade,
            BigDecimal requiredQuantityKg,
            BigDecimal maxPricePerKg,
            Double buyerLatitude,
            Double buyerLongitude,
            Double maxDistanceKm
    ) {}

    public record ScoreBreakdown(
            double materialCompatibility,
            double qualityCompatibility,
            double quantityAvailability,
            double distanceScore,
            double priceCompetitiveness,
            double supplierReliability
    ) {}

    public record MatchResult(
            WasteListing listing,
            String supplierName,
            double distanceKm,
            double totalScore,
            ScoreBreakdown breakdown
    ) {}

    public List<MatchResult> findBestMatches(MatchCriteria criteria) {
        List<WasteListing> published = listingRepo.findByLifecycleStateOrderByCreatedAtDesc(MaterialLifecycleState.PUBLISHED);
        double maxDist = criteria.maxDistanceKm() != null && criteria.maxDistanceKm() > 0 ? criteria.maxDistanceKm() : 300.0;

        List<MatchResult> results = new ArrayList<>();
        for (WasteListing listing : published) {
            if (listing.getAvailableQuantityKg().compareTo(BigDecimal.ZERO) <= 0) continue;
            Organization supplier = orgRepo.findById(listing.getOrganizationId()).orElse(null);

            double sMaterial = computeMaterialScore(criteria.desiredCategory(), listing.getMaterialCategory());
            double sQuality = computeQualityScore(criteria.preferredGrade(), listing);
            double sQuantity = computeQuantityScore(criteria.requiredQuantityKg(), listing.getAvailableQuantityKg());

            double distKm = computeDistanceKm(criteria.buyerLatitude(), criteria.buyerLongitude(),
                    listing.getLatitude(), listing.getLongitude());
            double sDistance = Math.max(0.0, 100.0 * (1.0 - (distKm / maxDist)));

            double sPrice = computePriceScore(criteria.maxPricePerKg(), listing.getExpectedPricePerKg());
            double sReliability = supplier != null
                    ? supplier.getTrustScore().doubleValue() * ("VERIFIED".equals(supplier.getVerificationStatus()) ? 1.0 : 0.7)
                    : 65.0;

            // Weighted Sum: 30% Material, 25% Quality, 15% Quantity, 10% Distance, 10% Price, 10% Reliability
            double total = 0.30 * sMaterial
                    + 0.25 * sQuality
                    + 0.15 * sQuantity
                    + 0.10 * sDistance
                    + 0.10 * sPrice
                    + 0.10 * sReliability;

            results.add(new MatchResult(
                    listing,
                    supplier != null ? supplier.getName() : "Industrial Supplier",
                    round2(distKm),
                    round2(total),
                    new ScoreBreakdown(round2(sMaterial), round2(sQuality), round2(sQuantity),
                            round2(sDistance), round2(sPrice), round2(sReliability))
            ));
        }

        results.sort(Comparator.comparingDouble(MatchResult::totalScore).reversed());
        return results;
    }

    private double computeMaterialScore(MaterialCategory desired, MaterialCategory actual) {
        if (desired == null) return 80.0;
        if (desired == actual) return 100.0;
        if (desired.name().startsWith("PLASTIC_") && actual.name().startsWith("PLASTIC_")) return 55.0;
        if (desired.name().startsWith("METAL_") && actual.name().startsWith("METAL_")) return 50.0;
        return 10.0;
    }

    private double computeQualityScore(String preferredGrade, WasteListing listing) {
        double base = listing.isQualityApproved() ? 85.0 : 55.0;
        if (preferredGrade != null && preferredGrade.equalsIgnoreCase(listing.getMaterialGrade())) {
            base += 15.0;
        }
        return Math.min(100.0, base);
    }

    private double computeQuantityScore(BigDecimal required, BigDecimal available) {
        if (required == null || required.compareTo(BigDecimal.ZERO) <= 0) return 90.0;
        if (available.compareTo(required) >= 0) return 100.0;
        return available.divide(required, 4, RoundingMode.HALF_UP).doubleValue() * 100.0;
    }

    private double computePriceScore(BigDecimal maxPrice, BigDecimal expectedPrice) {
        if (maxPrice == null || maxPrice.compareTo(BigDecimal.ZERO) <= 0) return 80.0;
        if (expectedPrice.compareTo(maxPrice) <= 0) {
            double discountRatio = maxPrice.subtract(expectedPrice).divide(maxPrice, 4, RoundingMode.HALF_UP).doubleValue();
            return Math.min(100.0, 75.0 + discountRatio * 25.0);
        }
        double overRatio = expectedPrice.subtract(maxPrice).divide(maxPrice, 4, RoundingMode.HALF_UP).doubleValue();
        return Math.max(0.0, 60.0 - overRatio * 100.0);
    }

    private double computeDistanceKm(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) return 25.0;
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
