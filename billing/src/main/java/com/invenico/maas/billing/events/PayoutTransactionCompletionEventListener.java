package com.invenico.maas.billing.events;

import com.invenico.maas.billing.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PayoutTransactionCompletionEventListener implements ApplicationListener<PayoutTransactionCreatedEvent> {

    private final PaymentService paymentService;

    @Override
    public void onApplicationEvent(PayoutTransactionCreatedEvent payoutTransactionCreatedEvent) {
        val completedPayoutTransactionId = payoutTransactionCreatedEvent.getPayoutTransactionId();
        paymentService.completedStatusUpdate(completedPayoutTransactionId);
    }
}
