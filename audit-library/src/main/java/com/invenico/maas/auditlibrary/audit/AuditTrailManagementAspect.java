package com.invenico.maas.auditlibrary.audit;

import static java.util.Objects.nonNull;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.events.OnCreateAuditEvent;
import com.invenico.maas.auditlibrary.request.RequestContextHolderIdentityImpl;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Aspect
public class AuditTrailManagementAspect {

    private static final List<String> EXCLUDE_RESOURCES = List.of("Member Biometrics");

    private final RequestContextHolderIdentityImpl requestContextHolderIdentity;

    private final ApplicationEventPublisher applicationEventPublisher;

    public AuditTrailManagementAspect(RequestContextHolderIdentityImpl requestContextHolderIdentity,
                                      ApplicationEventPublisher applicationEventPublisher) {
        this.requestContextHolderIdentity = requestContextHolderIdentity;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Around(value = "@annotation(audit)", argNames = "joinPoint,audit")
    public Object handleAuditTrail(final ProceedingJoinPoint joinPoint, final Audit audit) throws Throwable {

        log.info("### Auditing around action");

        val createAuditRequestBuilder = CreateAuditRequest.builder();

        if (!EXCLUDE_RESOURCES.contains(audit.resource())) {
            final Object[] arguments = joinPoint.getArgs();
            String requestString = Arrays.toString(arguments);

            for (final Map.Entry<Pattern, String> entry : getSensitiveData().entrySet()) {
                Matcher matcher = entry.getKey().matcher(requestString);
                requestString = matcher.replaceAll(entry.getValue());
            }

            createAuditRequestBuilder.arguments(requestString);
        }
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

        final Object result = joinPoint.proceed();

        var createdAudit = createAuditRequestBuilder.build();

        applicationEventPublisher.publishEvent(new OnCreateAuditEvent(this, createdAudit));

        return result;

    }

    private static Map<Pattern, String> getSensitiveData() {
        final Map<Pattern, String> data = new HashMap<>();
        data.put(Pattern.compile("(password\\s*=\\s*)([^,\\)]+)"), "$1********");
        data.put(Pattern.compile("(confirmPassword\\s*=\\s*)([^,\\)]+)"), "$1********");
        return data;
    }
}
