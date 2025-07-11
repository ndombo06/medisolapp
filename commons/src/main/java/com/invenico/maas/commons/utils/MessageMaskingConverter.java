package com.invenico.maas.commons.utils;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class MessageMaskingConverter extends ClassicConverter {

    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();

        val sensitiveData = getSensitiveData();

        for (Map.Entry<String, String> entry : sensitiveData.entrySet()) {
            message = message.replaceAll(entry.getKey(), entry.getValue());
        }

        return message;
    }

    private static Map<String, String> getSensitiveData() {
        Map<String, String> data = new HashMap<>();
        data.put("(\"password\"\\s*:\\s*\")[^\"]+(\")", "$1********$2");
        data.put("(\"confirmPassword\"\\s*:\\s*\")[^\"]+(\")", "$1********$2");

        data.put("(password\\s*=\\s*')[^']+(')", "$1********$2");
        data.put("(confirmPassword\\s*=\\s*')[^']+(')", "$1********$2");
        return data;
    }
}
