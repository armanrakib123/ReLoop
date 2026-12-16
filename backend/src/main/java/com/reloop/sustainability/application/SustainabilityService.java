package com.reloop.sustainability.application;

import com.reloop.recycling.domain.ProcessingBatch;
import com.reloop.recycling.infrastructure.ProcessingBatchRepository;
import com.reloop.waste.domain.MaterialCategory;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SustainabilityService {

    private static final Map<MaterialCategory, BigDecimal> AVOIDED_CO2E_FACTOR_PER_KG = new EnumMap<>(MaterialCategory.class);

    static {
        // Methodology-versioned conservative virgin-displacement factors (kg CO2e avoided per kg recycled)
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.TEXTILE_SCRAP, new BigDecimal("3.60"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.PLASTIC_HDPE, new BigDecimal("1.80"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.PLASTIC_PET, new BigDecimal("2.15"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.PLASTIC_PP, new BigDecimal("1.75"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.METAL_ALUMINUM, new BigDecimal("9.10"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.METAL_STEEL, new BigDecimal("1.65"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.PAPER_CARDBOARD, new BigDecimal("1.10"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.E_WASTE, new BigDecimal("4.50"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.CHEMICAL_SOLVENT, new BigDecimal("2.40"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.ORGANIC_BIOMASS, new BigDecimal("0.65"));
        AVOIDED_CO2E_FACTOR_PER_KG.put(MaterialCategory.GLASS_CULLET, new BigDecimal("0.32"));
    }

    private final WasteListingRepository listingRepo;
    private final ProcessingBatchRepository batchRepo;

    public SustainabilityService(WasteListingRepository listingRepo, ProcessingBatchRepository batchRepo) {
        this.listingRepo = listingRepo;
        this.batchRepo = batchRepo;
    }

    public record CircularityReport(
            String methodologyVersion,
            BigDecimal totalWasteRegisteredKg,
            BigDecimal totalDivertedFromLandfillKg,
            BigDecimal totalRecycledOutputKg,
            BigDecimal averageYieldPct,
            BigDecimal avoidedEmissionsKgCo2e,
            BigDecimal directProcessingEmissionsKgCo2e,
            BigDecimal netClimateBenefitKgCo2e,
            Map<MaterialCategory, BigDecimal> emissionFactorsPerKg
    ) {}

    @Transactional(readOnly = true)
    public CircularityReport computeCircularityReport() {
        List<WasteListing> listings = listingRepo.findAll();
        List<ProcessingBatch> batches = batchRepo.findAll();

        BigDecimal totalWaste = listings.stream()
                .map(WasteListing::getTotalQuantityKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRecycled = batches.stream()
                .map(ProcessingBatch::getRecycledOutputKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInputProcessed = batches.stream()
                .map(ProcessingBatch::getInputQuantityKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalEnergyKwh = batches.stream()
                .map(b -> b.getEnergyConsumedKwh() != null ? b.getEnergyConsumedKwh() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avoided = BigDecimal.ZERO;
        for (WasteListing l : listings) {
            BigDecimal diverted = l.getTotalQuantityKg().subtract(l.getAvailableQuantityKg());
            if (diverted.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal factor = AVOIDED_CO2E_FACTOR_PER_KG.getOrDefault(l.getMaterialCategory(), new BigDecimal("1.50"));
                avoided = avoided.add(diverted.multiply(factor));
            }
        }
        // Fallback if batches exist without direct listing depletion
        if (avoided.compareTo(BigDecimal.ZERO) == 0 && totalRecycled.compareTo(BigDecimal.ZERO) > 0) {
            avoided = totalRecycled.multiply(new BigDecimal("2.10"));
        }

        // Scope 2 grid factor ~0.58 kg CO2e / kWh
        BigDecimal directProcessing = totalEnergyKwh.multiply(new BigDecimal("0.58")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal avgYield = totalInputProcessed.compareTo(BigDecimal.ZERO) > 0
                ? totalRecycled.multiply(new BigDecimal("100")).divide(totalInputProcessed, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new CircularityReport(
                "ISO-14064-RELOOP-v1.2 (Avoided vs Direct separated)",
                totalWaste,
                totalInputProcessed,
                totalRecycled,
                avgYield,
                avoided.setScale(2, RoundingMode.HALF_UP),
                directProcessing,
                avoided.subtract(directProcessing).setScale(2, RoundingMode.HALF_UP),
                AVOIDED_CO2E_FACTOR_PER_KG
        );
    }
}
