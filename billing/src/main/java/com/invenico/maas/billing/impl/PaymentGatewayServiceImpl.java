package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.*;
import com.invenico.maas.billing.dto.response.ApiCredentials;
import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.billing.mappers.ExpressCheckoutMapper;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.service.PaymentGatewayService;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;

import static com.invenico.maas.billing.enums.PaymentType.SME_REGISTRATION;
import static com.invenico.maas.billing.enums.PaymentType.SME_SUBSCRIPTION;

@Service
@RequiredArgsConstructor
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

    private final PaymentClient paymentClient;

    private final ExpressCheckoutMapper expressCheckoutMapper;

    private final IntegrationDetailsRepository integrationDetailsRepository;

    private final IntegrationDetailsService integrationDetailsService;

    @Override
    public PaymentGatewayResponse initiatePayment(final PaymentMethodType method, final PaymentGatewayRequest request) {
        return switch (method) {
            case ECOCASH -> paymentClient.initiateExpressCheckout(expressCheckoutMapper.toEcocashRequest(request));
            case INNBUCKS -> paymentClient.initiateExpressCheckout(expressCheckoutMapper.toInnBucksRequest(request));
            case OMARI -> paymentClient.initiateExpressCheckout(expressCheckoutMapper.toOmariRequest(request));
            case SMILE_CASH -> paymentClient.initiateExpressCheckout(expressCheckoutMapper.toSmileCashRequest(request));
        };
    }

    @Override
    public PaymentGatewayResponse confirmPayment(final PaymentMethodType method, final ConfirmPaymentRequest confirmationRequest) {
        return switch (method) {
            case OMARI -> paymentClient.confirmPayment(expressCheckoutMapper.toConfirmOmari(confirmationRequest));
            case SMILE_CASH ->  paymentClient.confirmZbPayment(expressCheckoutMapper.toConfirmSmileCash(confirmationRequest));
            default -> throw new IllegalArgumentException("Confirmation not supported for " + method);
        };
    }

    @Override
    public PaymentGatewayResponse initiatePaymentGateway(final PaymentGatewayRequest request,
                                                         final Long serviceProviderId,
                                                         final PaymentType paymentType) {
        final ApiCredentials creds = resolveCredentials(serviceProviderId, paymentType);
        return paymentClient.initiateTransaction(creds.getApiKey(), creds.getApiSecret(), request);
    }

    private ApiCredentials resolveCredentials(final Long serviceProviderId, final PaymentType paymentType) {

        if (paymentType == SME_REGISTRATION || SME_SUBSCRIPTION == paymentType) {
            final CouncilIntegrationDetails integrationDetails = integrationDetailsService.getCityCouncilIntegrationDetails();
            if (integrationDetails == null) {
                throw new InvalidParameterException("Failed to initiate the payment. Please contact the system administrator.");
            }
            return new ApiCredentials(integrationDetails.getApiKey(), integrationDetails.getApiSecret());
        }

        if (serviceProviderId == null) {
            throw new InvalidParameterException("Failed to initiate the payment. Please contact the system administrator.");
        }

        return integrationDetailsRepository
                .findByServiceProviderId(serviceProviderId)
                .map(d -> new ApiCredentials(d.getApiKey(), d.getApiSecret()))
                .orElseThrow(() -> new InvalidParameterException("Failed to initiate payment. Please contact the system administrator."));
    }
}
