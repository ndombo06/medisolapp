package com.invenico.maas.audittrail.events;

import com.invenico.maas.auditlibrary.events.OnCreateAuditEvent;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import com.invenico.maas.audittrail.context.Audit;
import com.invenico.maas.audittrail.context.AuditActionRepository;
import com.invenico.maas.commons.ObjectMap;

@Component
@RequiredArgsConstructor
public class OnCreateAuditEventListener implements ApplicationListener<OnCreateAuditEvent> {

    private final AuditActionRepository auditActionRepository;

    @Override
    public void onApplicationEvent(OnCreateAuditEvent event) {

        val createAuditRequest = event.getCreateAuditRequest();

        var audit = ObjectMap.mapToEntity(createAuditRequest, Audit.class);

        auditActionRepository.save(audit);

    }
}
