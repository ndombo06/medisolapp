package com.invenico.maas.auditlibrary.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import com.invenico.maas.auditlibrary.audit.CreateAuditRequest;

@Getter
public class OnCreateAuditEvent extends ApplicationEvent {

    private final CreateAuditRequest createAuditRequest;

    public OnCreateAuditEvent(Object source, CreateAuditRequest createAuditRequest) {
        super(source);
        this.createAuditRequest = createAuditRequest;
    }

}
