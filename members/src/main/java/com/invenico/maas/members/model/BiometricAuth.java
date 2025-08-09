package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.dto.request.BiometricData;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "biometric_auth", indexes = {
        @Index(name = "idx_biometric_auth_authId", columnList = "authId"),
        @Index(name = "idx_biometric_auth_used", columnList = "used")
})
public class BiometricAuth extends AbstractAuditingEntity {

    @Id
    private String authId;

    private String membershipNumber;

    private boolean used;

    @Embedded
    private BiometricData biometricData;

    public BiometricAuth(String authId, boolean used, String membershipNumber, BiometricData biometricData) {
        this.authId = authId;
        this.used = used;
        this.membershipNumber = membershipNumber;
        this.biometricData = biometricData;
    }
}
