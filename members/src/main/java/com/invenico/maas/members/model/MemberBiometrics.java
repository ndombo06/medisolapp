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
@Table(name = "member_biometrics", indexes = {
        @Index(name = "idx_member_biometrics_id", columnList = "id"),
        @Index(name = "idx_member_biometrics_member_id", columnList = "memberId"),
        @Index(name = "idx_member_biometrics_created_date", columnList = "createdDate"),
        @Index(name = "idx_member_biometrics_indicator", columnList = "indicator"),
})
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
