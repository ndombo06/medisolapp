package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationExpressPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;

public interface RegistrationPaymentService {
    PaymentProcessingResponse makeSmeRegistrationPayment(MakeRegistrationPaymentRequest request);

    PaymentProcessingResponse makeMemberRegistrationPayment(MakeRegistrationPaymentRequest request);

    PaymentProcessingResponse makeRegistrationPayment(PayRegistrationPaymentRequest request);

    PaymentProcessingResponse makeRegistrationExpressPayment(PayRegistrationExpressPaymentRequest request);
}
