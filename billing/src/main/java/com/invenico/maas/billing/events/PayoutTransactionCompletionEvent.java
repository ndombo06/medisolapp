package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.PayoutTransaction;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PayoutTransactionCompletionEvent extends ApplicationEvent {

    private final PayoutTransaction completedTransaction;

    public PayoutTransactionCompletionEvent(Object source, PayoutTransaction completedTransaction) {
        super(source);
        this.completedTransaction = completedTransaction;
    }
}
