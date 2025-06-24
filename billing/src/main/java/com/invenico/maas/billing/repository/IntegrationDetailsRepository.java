package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.IntegrationDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegrationDetailsRepository extends JpaRepository<IntegrationDetails, Long> {
    IntegrationDetails findByServiceProviderId(long id);
}
