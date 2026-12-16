package com.reloop.recycling.application;

import com.reloop.audit.application.AuditService;
import com.reloop.common.BusinessException;
import com.reloop.common.CurrentUser;
import com.reloop.common.ResourceNotFoundException;
import com.reloop.common.SecurityContextUtil;
import com.reloop.recycling.domain.BatchGenealogyEdge;
import com.reloop.recycling.domain.ProcessingBatch;
import com.reloop.recycling.infrastructure.BatchGenealogyRepository;
import com.reloop.recycling.infrastructure.ProcessingBatchRepository;
import com.reloop.waste.domain.MaterialBatchEvent;
import com.reloop.waste.domain.MaterialLifecycleState;
import com.reloop.waste.domain.MaterialStateMachine;
import com.reloop.waste.domain.WasteListing;
import com.reloop.waste.infrastructure.MaterialBatchEventRepository;
import com.reloop.waste.infrastructure.WasteListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class RecyclingService {

    private final ProcessingBatchRepository batchRepo;
    private final BatchGenealogyRepository genealogyRepo;
    private final WasteListingRepository listingRepo;
    private final MaterialBatchEventRepository eventRepo;
    private final AuditService auditService;

    public RecyclingService(ProcessingBatchRepository batchRepo,
                            BatchGenealogyRepository genealogyRepo,
                            WasteListingRepository listingRepo,
                            MaterialBatchEventRepository eventRepo,
                            AuditService auditService) {
        this.batchRepo = batchRepo;
        this.genealogyRepo = genealogyRepo;
        this.listingRepo = listingRepo;
        this.eventRepo = eventRepo;
        this.auditService = auditService;
    }

    public record ParentInput(UUID parentBatchId, BigDecimal consumedKg, String transformationType) {}
    public record CreateProcessingBatchDto(
            String outputProductName,
            BigDecimal inputQuantityKg,
            BigDecimal recycledOutputKg,
            BigDecimal secondaryOutputKg,
            BigDecimal processLossKg,
            BigDecimal energyConsumedKwh,
            List<ParentInput> parentInputs
    ) {}
    public record GenealogyGraph(ProcessingBatch batch, List<BatchGenealogyEdge> upstreamInputs, List<BatchGenealogyEdge> downstreamOutputs) {}

    @Transactional
    public ProcessingBatch createProcessingBatch(CreateProcessingBatchDto dto) {
        CurrentUser actor = SecurityContextUtil.requireCurrentUser();
        UUID orgId = SecurityContextUtil.requireActiveOrganizationId();

        BigDecimal sec = dto.secondaryOutputKg() != null ? dto.secondaryOutputKg() : BigDecimal.ZERO;
        BigDecimal loss = dto.processLossKg() != null ? dto.processLossKg() : BigDecimal.ZERO;
        BigDecimal balanceSum = dto.recycledOutputKg().add(sec).add(loss);

        if (balanceSum.subtract(dto.inputQuantityKg()).abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException("Material mass balance mismatch: input (" + dto.inputQuantityKg()
                    + " kg) must equal recycled + secondary + processLoss (" + balanceSum + " kg)");
        }

        String code = "RCB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ProcessingBatch saved = batchRepo.save(new ProcessingBatch(
                orgId, code, dto.outputProductName(), dto.inputQuantityKg(),
                dto.recycledOutputKg(), sec, loss, dto.energyConsumedKwh()
        ));

        if (dto.parentInputs() != null) {
            for (ParentInput pi : dto.parentInputs()) {
                genealogyRepo.save(new BatchGenealogyEdge(
                        pi.parentBatchId(), saved.getId(), pi.consumedKg(),
                        pi.transformationType() != null ? pi.transformationType() : "RECYCLE"));

                listingRepo.findById(pi.parentBatchId()).ifPresent(listing -> {
                    if (listing.getLifecycleState() == MaterialLifecycleState.DELIVERED) {
                        MaterialStateMachine.validateTransition(listing.getLifecycleState(), MaterialLifecycleState.PROCESSED);
                        listing.setLifecycleState(MaterialLifecycleState.PROCESSED);
                        listingRepo.save(listing);
                        eventRepo.save(new MaterialBatchEvent(listing.getOrganizationId(), listing.getId(),
                                "RECYCLING_COMPLETED", MaterialLifecycleState.DELIVERED.name(),
                                MaterialLifecycleState.PROCESSED.name(), actor.userId(),
                                "Processed into " + code + " (" + dto.outputProductName() + ")"));
                    }
                });
            }
        }
        auditService.record(orgId, actor.userId(), "RECYCLING_BATCH_CREATED", "ProcessingBatch",
                saved.getId().toString(), code + " yield=" + saved.getYieldPct() + "%");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ProcessingBatch> listAll() {
        return batchRepo.findAll();
    }

    @Transactional(readOnly = true)
    public GenealogyGraph getGenealogy(UUID batchId) {
        ProcessingBatch batch = batchRepo.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Processing batch not found: " + batchId));
        return new GenealogyGraph(batch, genealogyRepo.findByChildBatchId(batchId), genealogyRepo.findByParentBatchId(batchId));
    }
}
