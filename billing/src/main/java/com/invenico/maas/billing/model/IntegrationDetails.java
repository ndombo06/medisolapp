package com.invenico.maas.billing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "integration_details", indexes = {
        @Index(name = "idx_integration_details_id", columnList = "id"),
        @Index(name = "idx_integration_details_service_provider_id", columnList = "serviceProviderId")
})
public class IntegrationDetails {

    @Id
    private String id;

    private String apiKey;

    private String apiSecret;

    @Column(nullable = false, unique = true)
    private Long serviceProviderId;
}
