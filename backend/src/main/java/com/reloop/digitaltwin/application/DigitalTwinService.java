package com.reloop.digitaltwin.application;

import com.reloop.waste.domain.MaterialCategory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DigitalTwinService {

    public record SimulationRequest(
            MaterialCategory materialCategory,
            double plannedMonthlyInputTons,
            double plantDailyCapacityTons,
            double electricityCostPerKwh,
            double targetSellingPricePerKg
    ) {}

    public record SimulationResult(
            MaterialCategory materialCategory,
            double plannedInputKg,
            double expectedRecycledOutputKg,
            double expectedSecondaryRecoverableKg,
            double expectedResidualLossKg,
            double yieldPct,
            double estimatedElectricityKwh,
            double estimatedElectricityCost,
            double requiredManpowerShifts,
            double capacityUtilizationPct,
            boolean capacityWarning,
            double projectedRevenue,
            double avoidedEmissionsKgCo2e,
            String recommendation
    ) {}

    public SimulationResult simulatePlantRun(SimulationRequest req) {
        double inputKg = req.plannedMonthlyInputTons() * 1000.0;
        double yieldRate = switch (req.materialCategory()) {
            case METAL_ALUMINUM, METAL_STEEL -> 0.90;
            case PLASTIC_HDPE, PLASTIC_PET, PLASTIC_PP -> 0.78;
            case TEXTILE_SCRAP -> 0.74;
            case PAPER_CARDBOARD -> 0.82;
            case GLASS_CULLET -> 0.88;
            default -> 0.70;
        };
        double secondaryRate = 0.12;
        double lossRate = Math.max(0.02, 1.0 - yieldRate - secondaryRate);

        double kwhPerTon = switch (req.materialCategory()) {
            case METAL_ALUMINUM, METAL_STEEL -> 620.0;
            case PLASTIC_HDPE, PLASTIC_PET, PLASTIC_PP -> 410.0;
            case TEXTILE_SCRAP -> 340.0;
            default -> 300.0;
        };

        double recycledKg = round2(inputKg * yieldRate);
        double secondaryKg = round2(inputKg * secondaryRate);
        double lossKg = round2(inputKg - recycledKg - secondaryKg);

        double monthlyCapacityTons = Math.max(1.0, req.plantDailyCapacityTons() * 26.0);
        double utilizationPct = round2((req.plannedMonthlyInputTons() / monthlyCapacityTons) * 100.0);
        boolean warning = utilizationPct > 95.0;

        double totalKwh = round2(req.plannedMonthlyInputTons() * kwhPerTon);
        double tariff = req.electricityCostPerKwh() > 0 ? req.electricityCostPerKwh() : 9.5;
        double elecCost = round2(totalKwh * tariff);
        double shifts = Math.ceil(req.plannedMonthlyInputTons() / Math.max(1.0, req.plantDailyCapacityTons())) * 2.0;

        double pricePerKg = req.targetSellingPricePerKg() > 0 ? req.targetSellingPricePerKg() : 95.0;
        double revenue = round2(recycledKg * pricePerKg);
        double co2Factor = switch (req.materialCategory()) {
            case TEXTILE_SCRAP -> 3.6;
            case METAL_ALUMINUM -> 9.1;
            case PLASTIC_PET -> 2.15;
            default -> 1.8;
        };
        double avoidedCo2 = round2(recycledKg * co2Factor);

        String rec = warning
                ? "Plant utilization exceeds 95% (" + utilizationPct + "%). Add an extra shift or split intake across satellite facility."
                : "Optimal capacity utilization (" + utilizationPct + "%). Expected positive circular margin and " + avoidedCo2 + " kg CO2e displacement.";

        return new SimulationResult(
                req.materialCategory(), inputKg, recycledKg, secondaryKg, lossKg,
                round2(yieldRate * 100.0), totalKwh, elecCost, shifts,
                utilizationPct, warning, revenue, avoidedCo2, rec
        );
    }

    private double round2(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
