package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.enums.KeyType;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CouncilIntegrationDetailsRepository extends JpaRepository<CouncilIntegrationDetails, Long> {
    Optional<CouncilIntegrationDetails> findByKeyType(KeyType keyType);
}
