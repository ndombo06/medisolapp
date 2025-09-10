package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CouncilIntegrationDetailsRepository extends JpaRepository<CouncilIntegrationDetails, Long> {
    @Query(value = "select * from council_integration_details limit 1", nativeQuery = true)
    Optional<CouncilIntegrationDetails> getCityCouncilIntegrationDetails();
}
