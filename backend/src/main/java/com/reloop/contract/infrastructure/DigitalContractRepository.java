package com.reloop.contract.infrastructure;

import com.reloop.contract.domain.DigitalContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DigitalContractRepository extends JpaRepository<DigitalContract, UUID> {
    List<DigitalContract> findBySellerOrgIdOrBuyerOrgIdOrderByCreatedAtDesc(UUID sellerOrgId, UUID buyerOrgId);
}
