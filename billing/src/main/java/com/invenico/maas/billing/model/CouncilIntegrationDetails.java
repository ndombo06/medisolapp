package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.invenico.maas.billing.enums.KeyType;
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

    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private KeyType keyType;

    @JsonProperty("keyTypeDescription")
    public String keyTypeDescription() {
        return keyType != null ? keyType.name() : null;
    }
}
