package com.invenico.maas.members.events;

import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateUpgradedMemberInvoiceEvent extends ApplicationEvent {
    private final Member member;
    private final Member previousMember;

    public CreateUpgradedMemberInvoiceEvent(Object source, Member member, Member previousMember) {
        super(source);
        this.member = member;
        this.previousMember = previousMember;
    }
}
