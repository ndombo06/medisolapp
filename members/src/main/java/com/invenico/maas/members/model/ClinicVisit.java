package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class ClinicVisit extends AbstractAuditingEntity {

    @Id
    private String id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime visitDate;

    @Lob
    private String reason;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "service_provider_id", nullable = false)
    private ServiceProvider serviceProvider;

    private int visitNumber;

    @OneToOne
    @JoinColumn(name = "biometric_auth", unique = true, nullable = false)
    private BiometricAuth biometricAuth;
}
