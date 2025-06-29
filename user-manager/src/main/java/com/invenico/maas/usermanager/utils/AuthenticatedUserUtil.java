package com.invenico.maas.usermanager.utils;

import com.invenico.maas.commons.exceptions.AccessDeniedException;
import lombok.val;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserUtil {

    public String getUsername() {
        val authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken
                ||
                authentication.getName().equals("anonymousUser")) {
            throw new AccessDeniedException("Access is denied");
        }
        return authentication.getName();
    }
}
