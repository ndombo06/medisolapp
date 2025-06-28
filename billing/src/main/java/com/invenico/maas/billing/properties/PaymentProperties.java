package com.invenico.maas.billing.properties;

import com.invenico.maas.billing.dto.response.ApiCredentials;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "payment-gateway")
public class PaymentProperties {
    private String url;
    private String memberReturnUrl;
    private String invoiceResultUrl;
    private String registrationResultUrl;
    private String apiKey;
    private String apiSecret;

    public ApiCredentials toCredentials() {
        return new ApiCredentials(apiKey, apiSecret);
    }
}
