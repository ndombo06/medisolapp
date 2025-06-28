package com.invenico.maas.billing.service;

import com.invenico.maas.billing.clients.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.IntegrationDetails;

public interface IntegrationDetailsService {
    IntegrationDetails getIntegrationDetails(Long serviceProviderId);

    IntegrationDetails upsertIntegrationDetails(CreateIntegrationDetailsRequest request);
}
