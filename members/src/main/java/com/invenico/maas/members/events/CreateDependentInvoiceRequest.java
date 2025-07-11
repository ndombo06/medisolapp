package com.invenico.maas.members.events;

import com.invenico.maas.members.model.Member;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CreateDependentInvoiceRequest extends ApplicationEvent {
    private final Member dependent;

    public CreateDependentInvoiceRequest(Object source, Member dependent) {
        super(source);
        this.dependent = dependent;
    }
}
