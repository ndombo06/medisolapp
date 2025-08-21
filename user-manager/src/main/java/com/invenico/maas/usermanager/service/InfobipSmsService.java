package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.client.InfobipFeignClient;
import com.invenico.maas.usermanager.dto.infobip.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class InfobipSmsService {
    
    private static final Logger logger = LoggerFactory.getLogger(InfobipSmsService.class);
    
    private final InfobipFeignClient infobipFeignClient;
    
    @Value("${infobip.api.key:App e92fd1b582bee0254c0ab8b4ff5eb728-b6f2bc0b-fa09-4728-9c08-2f59df4d09b9}")
    private String apiKey;
    
    @Value("${infobip.sender:InfoSMS}")
    private String defaultSender;
    
    public InfobipSmsService(InfobipFeignClient infobipFeignClient) {
        this.infobipFeignClient = infobipFeignClient;
    }
    
    public InfobipSmsResponse sendSms(String phoneNumber, String message) {
        return sendSms(phoneNumber, message, defaultSender);
    }
    
    public InfobipSmsResponse sendSms(String phoneNumber, String message, String sender) {
        try {
            InfobipContent content = new InfobipContent(message);
            InfobipDestination destination = new InfobipDestination(phoneNumber);
            InfobipMessage infobipMessage = new InfobipMessage(sender, Collections.singletonList(destination), content);
            InfobipSmsRequest request = new InfobipSmsRequest(Collections.singletonList(infobipMessage));
            
            logger.info("Sending SMS to {} via Infobip", phoneNumber);
            InfobipSmsResponse response = infobipFeignClient.sendSms(apiKey, request);
            logger.info("SMS sent successfully. BulkId: {}", response.getBulkId());
            
            return response;
        } catch (Exception e) {
            logger.error("Failed to send SMS to {} via Infobip", phoneNumber, e);
            throw new RuntimeException("Failed to send SMS", e);
        }
    }
}