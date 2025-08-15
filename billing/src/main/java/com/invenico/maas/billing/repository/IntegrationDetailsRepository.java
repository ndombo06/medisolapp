package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.IntegrationDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntegrationDetailsRepository extends JpaRepository<IntegrationDetails, Long> {
    Optional<IntegrationDetails> findByServiceProviderId(long serviceProviderId);
}
