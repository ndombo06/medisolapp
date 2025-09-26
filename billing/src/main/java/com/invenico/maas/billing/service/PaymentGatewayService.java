package com.invenico.maas.billing.service;

import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.ConfirmExpressPaymentRequest;
import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.members.enums.PaymentType;

public interface PaymentGatewayService {
    PaymentGatewayResponse initiateExpressPayment(final PaymentMethodType method, final PaymentGatewayRequest request,
                                                  final Long serviceProviderId, final PaymentType paymentType);

    PaymentGatewayResponse confirmPayment(Payment payment, ConfirmExpressPaymentRequest request);

    PaymentGatewayResponse initiatePaymentGateway(PaymentGatewayRequest request,
                                                  Long serviceProviderId,
                                                  PaymentType paymentType);
}
