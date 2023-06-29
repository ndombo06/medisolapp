package com.invenico.maas.auditlibrary.audit;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.events.OnCreateAuditEvent;
import com.invenico.maas.auditlibrary.request.RequestContextHolderIdentityImpl;

import java.util.Arrays;
import java.util.Date;

import static java.util.Objects.nonNull;

@Slf4j
@Component
@Aspect
public class AuditTrailManagementAspect {

    private final RequestContextHolderIdentityImpl requestContextHolderIdentity;

    private final ApplicationEventPublisher applicationEventPublisher;

    public AuditTrailManagementAspect(RequestContextHolderIdentityImpl requestContextHolderIdentity,
                                      ApplicationEventPublisher applicationEventPublisher) {
        this.requestContextHolderIdentity = requestContextHolderIdentity;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Around(value = "@annotation(audit)", argNames = "joinPoint,audit")
    public Object handleAuditTrail(final ProceedingJoinPoint joinPoint, final Audit audit) throws Throwable {

        log.debug("### Auditing around action");

        val createAuditRequestBuilder = CreateAuditRequest.builder();

        Object[] arguments = joinPoint.getArgs();

        createAuditRequestBuilder.arguments(Arrays.toString(arguments));
        createAuditRequestBuilder.browser(requestContextHolderIdentity.getBrowser());
        createAuditRequestBuilder.actionPerformed(audit.action());
        createAuditRequestBuilder.userAgent(requestContextHolderIdentity.getUserAgent());
        createAuditRequestBuilder.country(requestContextHolderIdentity.getCountry());
        createAuditRequestBuilder.remoteUser(requestContextHolderIdentity.getRemoteUser());
        createAuditRequestBuilder.dateCreated(new Date());
        createAuditRequestBuilder.resource(audit.resource());
        createAuditRequestBuilder.operatingSystem(requestContextHolderIdentity.getOperatingSystem());
        createAuditRequestBuilder.timeZone(requestContextHolderIdentity.getTimeZone());
        createAuditRequestBuilder.performedBy(requestContextHolderIdentity.getUsername());
        createAuditRequestBuilder.actionType(nonNull(audit.actionType()) ? audit.actionType().name() : null);
        createAuditRequestBuilder.host(requestContextHolderIdentity.getRemoteHost());
        createAuditRequestBuilder.sourceIP(requestContextHolderIdentity.getRemoteIp());

        Object result = joinPoint.proceed();
        /*try {

            val objectMapper = new ObjectMapper();
            val map = objectMapper.convertValue(result, Map.class);
            createAuditRequestBuilder.returnedData(objectMapper.writeValueAsString(map));

        } catch (JsonProcessingException e) {
            log.error("### Failed to converting to string", e);
            createAuditRequestBuilder.returnedData(e.getMessage());
        }
*/ //TODO To be fixed
        var createdAudit = createAuditRequestBuilder.build();

        applicationEventPublisher.publishEvent(new OnCreateAuditEvent(this, createdAudit));

        return result;

    }
}
