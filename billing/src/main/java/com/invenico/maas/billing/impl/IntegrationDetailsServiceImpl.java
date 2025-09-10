package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.request.CreateCouncilIntegrationDetailsRequest;
import com.invenico.maas.billing.dto.request.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.repository.CouncilIntegrationDetailsRepository;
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

    private final CouncilIntegrationDetailsRepository councilIntegrationDetailsRepository;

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
                    d.setId(UUID.randomUUID().toString());
                    return d;
                });

        integrationDetails.setApiKey(request.getApiKey());
        integrationDetails.setApiSecret(request.getApiSecret());

        return integrationDetailsRepository.save(integrationDetails);
    }

    @Override
    public CouncilIntegrationDetails upsertCityCouncilIntegrationDetails(
            final CreateCouncilIntegrationDetailsRequest request) {
        validate(request);

        final CouncilIntegrationDetails integrationDetails = councilIntegrationDetailsRepository
                .getCityCouncilIntegrationDetails()
                .orElseGet(() -> {
                    final CouncilIntegrationDetails d = new CouncilIntegrationDetails();
                    d.setId(UUID.randomUUID().toString());
                    return d;
                });

        integrationDetails.setApiKey(request.getApiKey());
        integrationDetails.setApiSecret(request.getApiSecret());

        return councilIntegrationDetailsRepository.save(integrationDetails);
    }

    @Override
    public CouncilIntegrationDetails getCityCouncilIntegrationDetails() {
        return councilIntegrationDetailsRepository.getCityCouncilIntegrationDetails()
                .orElse(null);
    }
}
