package com.invenico.maas.usermanager.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.invenico.maas.usermanager.client")
public class FeignClientConfig {
}