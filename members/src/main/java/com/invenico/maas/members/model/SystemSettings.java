package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.MembershipYear;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static com.invenico.maas.members.enums.MembershipYear.FROM_JOIN_DATE;

@Getter
@Setter
@Entity
@Table(name = "system_setting")
public class SystemSettings extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "minimum_employer_principal_members_for_waiving_waiting_period")
    private int minimumEmployerPrincipalMembersForWaivingWaitingPeriod = 20;

    @Column(name = "reserve_claims_for_unpaid_individual_members")
    private boolean reserveClaimsForUnpaidIndividualMembers = false;

    @Column(name = "individual_membership_year", nullable = false)
    private MembershipYear individualMembershipYear = FROM_JOIN_DATE;

}
