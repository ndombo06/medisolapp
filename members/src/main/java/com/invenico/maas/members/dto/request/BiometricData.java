package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.enums.BiometricDataIndicator;
import com.invenico.maas.members.enums.BiometricDataType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Embeddable
public class BiometricData {

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Biometric data type is required")
    private BiometricDataType type;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Biometric data indicator is required")
    private BiometricDataIndicator indicator;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @NotNull(message = "Biometric data is required")
    private String data;

    private int sequenceNumber;
}