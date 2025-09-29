package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.request.CreateCouncilIntegrationDetailsRequest;
import com.invenico.maas.billing.dto.request.CreateIntegrationDetailsRequest;
import com.invenico.maas.billing.enums.KeyType;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.IntegrationDetails;
import com.invenico.maas.billing.repository.CouncilIntegrationDetailsRepository;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
                .findByKeyType(request.getKeyType())
                .orElseGet(() -> {
                    final CouncilIntegrationDetails d = new CouncilIntegrationDetails();
                    d.setId(UUID.randomUUID().toString());
                    return d;
                });

        integrationDetails.setApiKey(request.getApiKey());
        integrationDetails.setApiSecret(request.getApiSecret());
        integrationDetails.setKeyType(request.getKeyType());

        return councilIntegrationDetailsRepository.save(integrationDetails);
    }

    @Override
    public List<CouncilIntegrationDetails> findAllIntegrationDetails() {
        return councilIntegrationDetailsRepository.findAll()
                .stream()
                .peek(details -> {
                    details.setApiKey(maskToLast8(details.getApiKey()));
                    details.setApiSecret(maskToLast8(details.getApiSecret()));
                })
                .toList();
    }

    private String maskToLast8(String value) {
        if (value == null) {
            return null;
        }
        int length = value.length();
        if (length <= 8) {
            return value;
        }
        String visible = value.substring(length - 8);
        String masked = "*".repeat(length - 8);
        return masked + visible;
    }


    @Override
    public CouncilIntegrationDetails findIntegrationDetailsByType(final KeyType keyType) {
        return councilIntegrationDetailsRepository.findByKeyType(keyType)
                .orElseThrow(() -> new RecordNotFoundException("Failed to initiate the payment." +
                        " Please contact the system administrator."));
    }
}
