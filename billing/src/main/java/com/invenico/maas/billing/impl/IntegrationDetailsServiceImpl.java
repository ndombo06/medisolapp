package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class IntegrationDetailsServiceImpl implements IntegrationDetailsService {

    private final IntegrationDetailsRepository integrationDetailsRepository;

    @Override
    public IntegrationDetails getIntegrationDetails(final Long serviceProviderId) {
        return integrationDetailsRepository.findByServiceProviderId(serviceProviderId)
                .orElse(null);
    }

    @Override
    @Transactional
    public IntegrationDetails upsertIntegrationDetails(final CreateIntegrationDetailsRequest request) {
        validate(request);

        final IntegrationDetails integrationDetails = integrationDetailsRepository
                .findByServiceProviderId(request.getServiceProviderId())
                .orElseGet(() -> {
                   final IntegrationDetails d = new IntegrationDetails();
                    d.setServiceProviderId(request.getServiceProviderId());
                    return d;
                });

        integrationDetails.setId(UUID.randomUUID().toString());
        integrationDetails.setApiKey(request.getApiKey());
        integrationDetails.setApiSecret(request.getApiSecret());

        return integrationDetailsRepository.save(integrationDetails);
    }
}
