package com.invenico.maas.usermanager.permissions;

import java.lang.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@PreAuthorize("hasAnyAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).UPDATE_PAYMENTS, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).SUPER_ADMIN, " +
        "T(com.invenico.maas.usermanager.model.SystemGroups).ADMIN)")
public @interface CanUpdatePayments {
}

