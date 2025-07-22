package com.invenico.maas.security.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {
    public static final String[] PUBLIC_ENDPOINTS = {

            // Authentication APIs
            "/v1/authenticate",
            "/v1/authenticate/service-providers",
            "/v1/authenticate/member",

            // User actions
            "/v1/users/forgot-password",
            "/v1/users/reset-password",

            // File download
            "/v1/file-storage/download/**",
            "/v1/file-storage/upload",

            // File Webhook
            "/v1/payments/webhook",

            // plans
            "/v1/plans/all",
            "/v1/service-providers/all",

            //Registration
            "/v1/vendors/register",
            "/v1/members/register",

            // Actuator
            "/actuator/health",

            // Swagger/OpenAPI docs
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/v3/api-docs/**"
    };

}
