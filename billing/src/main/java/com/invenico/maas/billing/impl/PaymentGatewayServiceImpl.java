package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.ConfirmExpressPaymentRequest;
import com.invenico.maas.billing.dto.response.ApiCredentials;
import com.invenico.maas.billing.enums.KeyType;
import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.billing.mappers.ExpressCheckoutMapper;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import com.invenico.maas.billing.service.PaymentGatewayService;
import com.invenico.maas.members.enums.PaymentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;

import static com.invenico.maas.members.enums.PaymentType.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

    private final PaymentClient paymentClient;

    private final ExpressCheckoutMapper expressCheckoutMapper;

    private final IntegrationDetailsRepository integrationDetailsRepository;

    private final IntegrationDetailsService integrationDetailsService;

    @Override
    public PaymentGatewayResponse initiateExpressPayment(final PaymentMethodType method, final PaymentGatewayRequest request,
                                                         final Long serviceProviderId, final PaymentType paymentType) {
        final ApiCredentials creds = resolveCredentials(serviceProviderId, paymentType);
        return switch (method) {
            case ECOCASH ->
                    paymentClient.initiateExpressCheckout(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toEcocashRequest(request));
            case INNBUCKS ->
                    paymentClient.initiateExpressCheckout(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toInnBucksRequest(request));
            case OMARI ->
                    paymentClient.initiateExpressCheckout(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toOmariRequest(request));
            case SMILE_CASH, WALLETPLUS ->
                    paymentClient.initiateExpressCheckout(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toSmileCashRequest(request));
        };
    }

    @Override
    public PaymentGatewayResponse confirmPayment(final Payment payment,
                                                 final ConfirmExpressPaymentRequest confirmationRequest) {
        final ApiCredentials creds = resolveCredentials(payment.getServiceProviderId(), payment.getPaymentType());
        return switch (PaymentMethodType.valueOf(payment.getPaymentMethod())) {
            case OMARI ->
                    paymentClient.confirmPayment(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toConfirmOmari(confirmationRequest, payment));
            case SMILE_CASH, WALLETPLUS ->
                    paymentClient.confirmZbPayment(creds.getApiKey(), creds.getApiSecret(), expressCheckoutMapper.toConfirmSmileCash(confirmationRequest, payment));
            default ->
                    throw new IllegalArgumentException("Confirmation not supported for " + payment.getPaymentMethod());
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
            final CouncilIntegrationDetails integrationDetails =
                    integrationDetailsService.findIntegrationDetailsByType(KeyType.CITY_COUNCIL_MERCHANT);
            return new ApiCredentials(integrationDetails.getApiKey(), integrationDetails.getApiSecret());
        }

        if (paymentType == FUNERAL_COVER_PREMIUM) {
            final CouncilIntegrationDetails integrationDetails =
                    integrationDetailsService.findIntegrationDetailsByType(KeyType.ZB_LIFE_MERCHANT);
            return new ApiCredentials(integrationDetails.getApiKey(), integrationDetails.getApiSecret());
        }

        if (serviceProviderId == null) {
            log.info("Service provider id not found for payment gateway");
            throw new InvalidParameterException("Failed to initiate the payment. Please contact the system administrator.");
        }
        log.info("Payment gateway for payment gateway service provider {}", serviceProviderId);
        return integrationDetailsRepository
                .findByServiceProviderId(serviceProviderId)
                .map(d -> new ApiCredentials(d.getApiKey(), d.getApiSecret()))
                .orElseThrow(() -> new InvalidParameterException("Failed to initiate payment. Please contact the system administrator."));
    }
}
