package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.BiometricDataIndicator;
import com.invenico.maas.members.enums.BiometricDataType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "member_biometrics")
public class MemberBiometrics extends AbstractAuditingEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private BiometricDataType type;

    @Enumerated(EnumType.STRING)
    private BiometricDataIndicator indicator;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String data;

    private int sequenceNumber;

    @Column(nullable = false)
    private Long memberId;
}
