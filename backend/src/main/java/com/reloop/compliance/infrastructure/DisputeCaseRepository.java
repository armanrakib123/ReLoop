package com.reloop.compliance.infrastructure;

import com.reloop.compliance.domain.DisputeCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DisputeCaseRepository extends JpaRepository<DisputeCase, UUID> {
    List<DisputeCase> findByOrderByCreatedAtDesc();
}
