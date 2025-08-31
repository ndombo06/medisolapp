package com.invenico.maas.usermanager.permissions;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@PreAuthorize("hasAnyAuthority(" +
        "T(com.invenico.maas.usermanager.model.SystemGroups).SME, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).AGENT, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).MEMBER)")
public @interface CanMakeRegistrationPayment {}
