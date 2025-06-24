package com.invenico.maas.billing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "integration_details")
public class IntegrationDetails {

    @Id
    private String id;

    private String apiKey;

    private String apiSecret;

    @Column(nullable = false)
    private Long serviceProviderId;
}
