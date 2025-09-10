package com.invenico.maas.billing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "council_integration_details", indexes = {
        @Index(name = "idx_council_integration_details_id", columnList = "id")
})
public class CouncilIntegrationDetails {

    @Id
    private String id;

    private String apiKey;

    private String apiSecret;
}
