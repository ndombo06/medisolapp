package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.WaitingPolicyType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "waiting_period_policy")
public class WaitingPolicyPolicy extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "waiting_policy_type")
    @Enumerated(EnumType.STRING)
    private WaitingPolicyType waitingPolicyType;

    @Column(name = "mandatory_waiting_period")
    private int mandatoryWaitingPeriod;
/*
    private PeriodIsPreviousScheme lessThan24MonthsOrNoCover;

    private PeriodIsPreviousScheme moreThan24Months;
*/

}
