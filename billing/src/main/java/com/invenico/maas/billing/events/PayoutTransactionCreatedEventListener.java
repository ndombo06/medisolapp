package com.invenico.maas.billing.events;

import com.invenico.maas.billing.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PayoutTransactionCreatedEventListener implements ApplicationListener<PayoutTransactionCreatedEvent> {

    private final PaymentService paymentService;

    @Override
    public void onApplicationEvent(PayoutTransactionCreatedEvent payoutTransactionCreatedEvent) {

        val payments = payoutTransactionCreatedEvent.getPayments();
        val payoutTransactionId = payoutTransactionCreatedEvent.getPayoutTransactionId();

        paymentService.addPayoutTransactionIdToPayment(payoutTransactionId, payments);
    }
}
