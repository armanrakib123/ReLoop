package com.reloop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reloop.finance.application.FinanceService;
import com.reloop.waste.domain.HazardLevel;
import com.reloop.waste.domain.MaterialCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReLoopIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FinanceService financeService;

    private JsonNode login(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new LoginPayload(email, password));
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString());
    }

    private String loginTokenForOrgCode(String email, String password, String orgCode) throws Exception {
        JsonNode auth = login(email, password);
        String token = auth.get("accessToken").asText();
        for (JsonNode m : auth.get("memberships")) {
            if (orgCode.equals(m.get("organizationCode").asText())) {
                String orgId = m.get("organizationId").asText();
                MvcResult sw = mockMvc.perform(post("/api/v1/auth/switch-organization")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"organizationId\":\"" + orgId + "\"}"))
                        .andExpect(status().isOk())
                        .andReturn();
                return objectMapper.readTree(sw.getResponse().getContentAsString()).get("accessToken").asText();
            }
        }
        return token;
    }

    record LoginPayload(String email, String password) {}

    @Test
    void multiOrgUserCanSwitchOrganizationAndTenantIsolationBlocksCrossTenantMutation() throws Exception {
        JsonNode rahmanAuth = login("rahman@dhakaknit.bd", "Password123!");
        assertThat(rahmanAuth.get("memberships").size()).isEqualTo(2);
        String token = loginTokenForOrgCode("rahman@dhakaknit.bd", "Password123!", "DKT-BD");

        // Create listing under Dhaka Knitwear
        String listingJson = """
                {
                  "title": "Test Cotton Scrap Lot",
                  "description": "Pre-consumer cotton trim",
                  "materialCategory": "TEXTILE_SCRAP",
                  "materialGrade": "GRADE_A",
                  "hazardLevel": "LOW",
                  "totalQuantityKg": 1200.0,
                  "expectedPricePerKg": 65.0,
                  "currency": "BDT",
                  "city": "Dhaka",
                  "recurring": false
                }
                """;
        MvcResult createdRes = mockMvc.perform(post("/api/v1/waste/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listingJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lifecycleState").value("CREATED"))
                .andReturn();
        String listingId = objectMapper.readTree(createdRes.getResponse().getContentAsString()).get("id").asText();

        // Buyer in EcoPoly tries to classify Dhaka Knitwear's listing -> 403 Forbidden (Tenant Isolation)
        String buyerToken = login("buyer@ecopoly.bd", "Password123!").get("accessToken").asText();
        mockMvc.perform(post("/api/v1/waste/listings/" + listingId + "/classify")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialCategory\":\"TEXTILE_SCRAP\",\"materialGrade\":\"GRADE_A\",\"hazardLevel\":\"LOW\"}"))
                .andExpect(status().isForbidden());

        // Multi-org user switches to second organization (EcoPoly)
        String secondOrgId = rahmanAuth.get("memberships").get(1).get("organizationId").asText();
        mockMvc.perform(post("/api/v1/auth/switch-organization")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":\"" + secondOrgId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeOrganizationId").value(secondOrgId));
    }

    @Test
    void stateMachineAndHazardousApprovalPreventPrematurePublishAndOverselling() throws Exception {
        String sellerToken = loginTokenForOrgCode("rahman@dhakaknit.bd", "Password123!", "DKT-BD");
        String buyerToken = login("buyer@ecopoly.bd", "Password123!").get("accessToken").asText();

        // Create hazardous listing -> cannot publish directly
        String hazJson = """
                {
                  "title": "Hazardous Chemical Residue",
                  "description": "Needs multi-level signoff",
                  "materialCategory": "CHEMICAL_SOLVENT",
                  "materialGrade": "HAZ",
                  "hazardLevel": "HAZARDOUS_RESTRICTED",
                  "totalQuantityKg": 500.0,
                  "expectedPricePerKg": 40.0,
                  "currency": "BDT",
                  "city": "Dhaka",
                  "recurring": false
                }
                """;
        String hazId = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/waste/listings")
                                .header("Authorization", "Bearer " + sellerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(hazJson))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asText();

        // Trying to publish from CREATED or without approvals fails
        mockMvc.perform(post("/api/v1/waste/listings/" + hazId + "/publish")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().is4xxClientError());

        // Low-risk flow: CREATED -> CLASSIFIED -> PUBLISHED, then test overselling prevention
        String lowJson = """
                {
                  "title": "HDPE Regrind 1000kg",
                  "description": "Clean regrind",
                  "materialCategory": "PLASTIC_HDPE",
                  "materialGrade": "GRADE_A",
                  "hazardLevel": "LOW",
                  "totalQuantityKg": 1000.0,
                  "expectedPricePerKg": 80.0,
                  "currency": "BDT",
                  "city": "Dhaka",
                  "recurring": false
                }
                """;
        String lowId = objectMapper.readTree(
                mockMvc.perform(post("/api/v1/waste/listings")
                                .header("Authorization", "Bearer " + sellerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(lowJson))
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asText();

        mockMvc.perform(post("/api/v1/waste/listings/" + lowId + "/classify")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialCategory\":\"PLASTIC_HDPE\",\"materialGrade\":\"GRADE_A\",\"hazardLevel\":\"LOW\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/waste/listings/" + lowId + "/publish")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lifecycleState").value("PUBLISHED"));

        // Two competing offers of 1000 kg each
        String offerPayload = "{\"listingId\":\"" + lowId + "\",\"offerType\":\"BUYER_OFFER\",\"quantityKg\":1000.0,\"pricePerKg\":79.0}";
        String offer1Id = objectMapper.readTree(mockMvc.perform(post("/api/v1/marketplace/offers")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offerPayload))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        String offer2Id = objectMapper.readTree(mockMvc.perform(post("/api/v1/marketplace/offers")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offerPayload))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        // First accept succeeds and reserves full 1000 kg
        mockMvc.perform(post("/api/v1/marketplace/offers/" + offer1Id + "/accept")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contractNumber").exists());

        // Second accept MUST fail with 409 Conflict (overselling prevented!)
        mockMvc.perform(post("/api/v1/marketplace/offers/" + offer2Id + "/accept")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isConflict());
    }

    @Test
    void inspectorCannotSelfApproveRestrictedInspection() throws Exception {
        String inspectorToken = login("inspector@sgslab.bd", "Password123!").get("accessToken").asText();
        String sellerToken = loginTokenForOrgCode("rahman@dhakaknit.bd", "Password123!", "DKT-BD");

        String listingId = objectMapper.readTree(mockMvc.perform(get("/api/v1/waste/listings")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get(0).get("id").asText();

        String inspId = objectMapper.readTree(mockMvc.perform(post("/api/v1/inspections")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":\"" + listingId + "\",\"independentReviewRequired\":true,\"notes\":\"Check\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/inspections/" + inspId + "/results")
                        .header("Authorization", "Bearer " + inspectorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contaminationPct\":1.5,\"moisturePct\":2.0,\"assignedGrade\":\"GRADE_A\",\"labReportRef\":\"LAB-77\"}"))
                .andExpect(status().isOk());

        // Same inspector tries to approve -> 403 Segregation of Duties
        mockMvc.perform(post("/api/v1/inspections/" + inspId + "/approve")
                        .header("Authorization", "Bearer " + inspectorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\":true,\"notes\":\"Self check\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void smartMatchingDigitalTwinAndOfflineSyncIdempotencyWork() throws Exception {
        String buyerToken = login("buyer@ecopoly.bd", "Password123!").get("accessToken").asText();

        // Smart Matching Engine
        mockMvc.perform(post("/api/v1/marketplace/match")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"desiredCategory\":\"TEXTILE_SCRAP\",\"preferredGrade\":\"GRADE_A\",\"requiredQuantityKg\":8000,\"maxPricePerKg\":75,\"buyerLatitude\":23.99,\"buyerLongitude\":90.42,\"maxDistanceKm\":200}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalScore").isNumber());

        // Digital Twin Simulation
        mockMvc.perform(post("/api/v1/digital-twin/simulate")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialCategory\":\"PLASTIC_HDPE\",\"plannedMonthlyInputTons\":20,\"plantDailyCapacityTons\":1.0,\"electricityCostPerKwh\":9.5,\"targetSellingPricePerKg\":110}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expectedRecycledOutputKg").value(15600.0));

        // Offline Sync Idempotency
        String opId = "OP-FIELD-" + UUID.randomUUID();
        String syncBody = "{\"deviceId\":\"TAB-01\",\"operations\":[{\"operationId\":\"" + opId + "\",\"operationType\":\"WEIGHBRIDGE_DRAFT\",\"summary\":\"10000kg\",\"conflictDetected\":false}]}";
        mockMvc.perform(post("/api/v1/sync/batch")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(syncBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appliedCount").value(1));

        // Second submission of same operationId -> DUPLICATE_IGNORED
        mockMvc.perform(post("/api/v1/sync/batch")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(syncBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duplicateIgnoredCount").value(1));

        // Verify double-entry seeded ledger balances
        var ledger = financeService.listLedger();
        assertThat(ledger).isNotEmpty();
        for (var entry : ledger) {
            assertThat(entry.totalDebit()).isEqualByComparingTo(entry.totalCredit());
        }
    }

    @Test
    void weighbridgeDiscrepancyTriggersAutoWeightDispute() throws Exception {
        String sellerToken = loginTokenForOrgCode("rahman@dhakaknit.bd", "Password123!", "DKT-BD");
        String buyerToken = login("buyer@ecopoly.bd", "Password123!").get("accessToken").asText();
        String dispatchToken = login("dispatch@greenhaul.bd", "Password123!").get("accessToken").asText();

        // Create, classify, publish 5000 kg
        String lowJson = """
                {
                  "title": "Polyester Trim 5000kg",
                  "description": "For weighbridge test",
                  "materialCategory": "TEXTILE_SCRAP",
                  "materialGrade": "GRADE_A",
                  "hazardLevel": "LOW",
                  "totalQuantityKg": 5000.0,
                  "expectedPricePerKg": 60.0,
                  "currency": "BDT",
                  "city": "Dhaka",
                  "recurring": false
                }
                """;
        String listingId = objectMapper.readTree(mockMvc.perform(post("/api/v1/waste/listings")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(lowJson))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/waste/listings/" + listingId + "/classify")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialCategory\":\"TEXTILE_SCRAP\",\"materialGrade\":\"GRADE_A\",\"hazardLevel\":\"LOW\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/waste/listings/" + listingId + "/publish")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk());

        String offerId = objectMapper.readTree(mockMvc.perform(post("/api/v1/marketplace/offers")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":\"" + listingId + "\",\"offerType\":\"BUYER_OFFER\",\"quantityKg\":5000.0,\"pricePerKg\":60.0}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        String contractId = objectMapper.readTree(mockMvc.perform(post("/api/v1/marketplace/offers/" + offerId + "/accept")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/contracts/" + contractId + "/sign")
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE_SIGNED"));

        String shipId = objectMapper.readTree(mockMvc.perform(post("/api/v1/shipments")
                        .header("Authorization", "Bearer " + dispatchToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contractId\":\"" + contractId + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/shipments/" + shipId + "/assign-driver")
                        .header("Authorization", "Bearer " + dispatchToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehiclePlate\":\"DHAKA-1122\",\"driverName\":\"Karim\",\"driverPhone\":\"01700000000\"}"))
                .andExpect(status().isOk());

        // Origin net = 5000 kg (11200 gross - 6200 tare)
        mockMvc.perform(post("/api/v1/shipments/" + shipId + "/dispatch")
                        .header("Authorization", "Bearer " + dispatchToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grossWeightKg\":11200,\"tareWeightKg\":6200,\"proofOfPickupRef\":\"POP-WB\"}"))
                .andExpect(status().isOk());

        // Destination net = 4600 kg (10800 gross - 6200 tare) -> 8% discrepancy (>2% tolerance) -> WEIGHT_DISPUTED
        mockMvc.perform(post("/api/v1/shipments/" + shipId + "/deliver")
                        .header("Authorization", "Bearer " + dispatchToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grossWeightKg\":10800,\"tareWeightKg\":6200,\"proofOfDeliveryRef\":\"POD-SHORT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WEIGHT_DISPUTED"))
                .andExpect(jsonPath("$.discrepancyKg").value(400.0));
    }
}
