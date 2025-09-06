package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.CreateCouncilIntegrationDetailsRequest;
import com.invenico.maas.billing.dto.request.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.IntegrationDetails;

public interface IntegrationDetailsService {
    IntegrationDetails getIntegrationDetails(Long serviceProviderId);

    IntegrationDetails upsertIntegrationDetails(CreateIntegrationDetailsRequest request);

    CouncilIntegrationDetails upsertCityCouncilIntegrationDetails(CreateCouncilIntegrationDetailsRequest request);

    CouncilIntegrationDetails getCityCouncilIntegrationDetails();
}
