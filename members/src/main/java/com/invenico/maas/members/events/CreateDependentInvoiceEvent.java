package com.invenico.maas.members.events;

import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateDependentInvoiceEvent extends ApplicationEvent {
    private final Member dependent;

    public CreateDependentInvoiceEvent(Object source, Member dependent) {
        super(source);
        this.dependent = dependent;
    }
}
