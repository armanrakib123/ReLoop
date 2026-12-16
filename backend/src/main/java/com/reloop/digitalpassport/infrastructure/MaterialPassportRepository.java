package com.reloop.digitalpassport.infrastructure;

import com.reloop.digitalpassport.domain.MaterialPassport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MaterialPassportRepository extends JpaRepository<MaterialPassport, UUID> {
    Optional<MaterialPassport> findByPassportCode(String passportCode);
}
