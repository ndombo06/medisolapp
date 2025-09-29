package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.CreateCouncilIntegrationDetailsRequest;
import com.invenico.maas.billing.dto.request.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.enums.KeyType;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.IntegrationDetails;

import java.util.List;

public interface IntegrationDetailsService {
    IntegrationDetails getIntegrationDetails(Long serviceProviderId);

    IntegrationDetails upsertIntegrationDetails(CreateIntegrationDetailsRequest request);

    CouncilIntegrationDetails upsertCityCouncilIntegrationDetails(CreateCouncilIntegrationDetailsRequest request);

    List<CouncilIntegrationDetails> findAllIntegrationDetails();

    CouncilIntegrationDetails findIntegrationDetailsByType(KeyType keyType);
}
