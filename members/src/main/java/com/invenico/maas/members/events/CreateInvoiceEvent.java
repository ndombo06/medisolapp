package com.invenico.maas.members.events;

import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateInvoiceEvent extends ApplicationEvent {

    private final Member member;

    public CreateInvoiceEvent(Object source, Member member) {
        super(source);
        this.member = member;
    }
}
