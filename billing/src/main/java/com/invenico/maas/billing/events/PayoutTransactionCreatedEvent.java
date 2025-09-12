package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Payment;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.Collection;

@Getter
public class PayoutTransactionCreatedEvent extends ApplicationEvent {

    private final Long payoutTransactionId;
    private final Collection<Payment> payments;

    public PayoutTransactionCreatedEvent(Object source, Long payoutTransactionId, Collection<Payment> payments) {
        super(source);
        this.payoutTransactionId = payoutTransactionId;
        this.payments = payments;
    }

}
