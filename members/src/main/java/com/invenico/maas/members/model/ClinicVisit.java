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
@Table(indexes = {
        @Index(name = "idx_clinic_visit_member_id", columnList = "member_id"),
        @Index(name = "idx_clinic_visit_created_date", columnList = "createdDate"),
        @Index(name = "idx_clinic_visit_id", columnList = "id"),
        @Index(name = "idx_clinic_visit_service_provider_id", columnList = "service_provider_id"),
        @Index(name = "idx_clinic_visit_biometric_auth", columnList = "biometric_auth")
})
public class ClinicVisit extends AbstractAuditingEntity {

    @Id
    private String id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime visitDate;

    @Lob
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_provider_id", nullable = false)
    private ServiceProvider serviceProvider;

    private int visitNumber;

    @Column(name = "number_of_visits_left")
    private int numberOfVisitsLeft;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biometric_auth", unique = true, nullable = false)
    private BiometricAuth biometricAuth;
}
