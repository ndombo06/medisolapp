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

    @Column(name = "name")
    private String name;

    @Column(name = "waiting_policy_type")
    @Enumerated(EnumType.STRING)
    private WaitingPolicyType waitingPolicyType;

    @Column(name = "less_than_90_days_waiting_period")
    private int lessThan90DaysWaitingPeriod;

    @Column(name = "more_than_90_days_waiting_period")
    private int moreThan90DaysWaitingPeriod;


}
