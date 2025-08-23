package com.invenico.maas.usermanager.permissions;

import java.lang.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@PreAuthorize("hasAnyAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).TERMINATE_MEMBER, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).MEMBER, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).SME, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).SUPER_ADMIN, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).ADMIN, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).CLERK, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).AGENT)")
public @interface CanTerminateMember {
}

