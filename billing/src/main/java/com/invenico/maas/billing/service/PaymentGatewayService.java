package com.invenico.maas.billing.service;

import com.invenico.maas.billing.clients.ConfirmPaymentRequest;
import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.billing.enums.PaymentType;

public interface PaymentGatewayService {
    PaymentGatewayResponse initiatePayment(PaymentMethodType method, PaymentGatewayRequest request);

    PaymentGatewayResponse confirmPayment(PaymentMethodType method, ConfirmPaymentRequest confirmationRequest);

    PaymentGatewayResponse initiatePaymentGateway(PaymentGatewayRequest request,
                                                  Long serviceProviderId,
                                                  PaymentType paymentType);
}
