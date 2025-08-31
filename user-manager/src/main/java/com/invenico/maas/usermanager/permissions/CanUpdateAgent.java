package com.invenico.maas.usermanager.permissions;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@PreAuthorize("hasAnyAuthority(" +
        "T(com.invenico.maas.usermanager.model.SystemPermissions).UPDATE_AGENT, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).SUPER_ADMIN, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).ADMIN, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).CLERK)")
public @interface CanUpdateAgent {}
