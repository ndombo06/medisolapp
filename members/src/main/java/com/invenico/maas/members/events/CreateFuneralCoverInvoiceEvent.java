package com.invenico.maas.members.events;

import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateFuneralCoverInvoiceEvent extends ApplicationEvent {

    private final Member member;

    public CreateFuneralCoverInvoiceEvent(Object source, Member member) {
        super(source);
        this.member = member;
    }
}
