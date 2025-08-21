package com.invenico.maas;

import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.usermanager.client.InfobipFeignClient;
import com.invenico.maas.usermanager.dto.infobip.*;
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

import java.util.Collections;

@EnableCaching
@SpringBootApplication(scanBasePackages="com.invenico")
@EnableScheduling
@EnableAsync
@EnableFeignClients
@EnableJpaAuditing
@EnableAspectJAutoProxy
@EnableBatchProcessing
@EnableConfigurationProperties(value = {PaymentProperties.class})
public class MaasApplication implements CommandLineRunner {

    private final InfobipFeignClient infobipFeignClient;

    public MaasApplication(InfobipFeignClient infobipFeignClient) {
        this.infobipFeignClient = infobipFeignClient;
    }

    public static void main(String[] args) {
        SpringApplication.run(MaasApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Testing InfobipFeignClient...");
        
        try {
            InfobipDestination destination = new InfobipDestination();
            destination.setTo("263775091262");
            
            InfobipContent content = new InfobipContent();
            content.setText("Test message from Spring Boot application");
            
            InfobipMessage message = new InfobipMessage();
            message.setSender("MAAS");
            message.setDestinations(Collections.singletonList(destination));
            message.setContent(content);
            
            InfobipSmsRequest request = new InfobipSmsRequest();
            request.setMessages(Collections.singletonList(message));
            
            String apiKey = "App e92fd1b582bee0254c0ab8b4ff5eb728-b6f2bc0b-fa09-4728-9c08-2f59df4d09b9";
            
            System.out.println("Sending SMS request to Infobip...");
            InfobipSmsResponse response = infobipFeignClient.sendSms(apiKey, request);
            
            if (response != null) {
                System.out.println("SMS sent successfully!");
                System.out.println("Response: " + response);
            } else {
                System.out.println("Failed to send SMS - null response");
            }
            
        } catch (Exception e) {
            System.err.println("Error testing InfobipFeignClient: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("InfobipFeignClient test completed.");
    }
}
