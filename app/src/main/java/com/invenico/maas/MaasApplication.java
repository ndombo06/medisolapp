package com.invenico.maas;

import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.notifications.smses.SmsService;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableCaching
@SpringBootApplication(scanBasePackages = "com.invenico")
@EnableScheduling
@EnableAsync
@EnableFeignClients
@EnableJpaAuditing
@EnableAspectJAutoProxy
@EnableBatchProcessing
@EnableConfigurationProperties(value = {PaymentProperties.class})
public class MaasApplication {

    public static void main(String[] args) {
        SpringApplication.run(MaasApplication.class, args);
    }

}
