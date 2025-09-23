package com.invenico.maas.members.events;

import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateInvoiceEvent extends ApplicationEvent {

    private final Member member;

    private final InvoiceType invoiceType;

    public CreateInvoiceEvent(Object source, Member member, InvoiceType invoiceType) {
        super(source);
        this.member = member;
        this.invoiceType = invoiceType;
    }
}
