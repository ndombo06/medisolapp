package com.invenico.maas.members.model;

import static com.invenico.maas.members.enums.MembershipYear.FROM_JOIN_DATE;
import static com.invenico.maas.members.enums.MembershipYear.FROM_YEAR_BEGINNING;
import static java.util.Objects.isNull;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.MembershipYear;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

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

  @Column(name = "reserve_claims_for_unpaid_corporate_members")
  private boolean reserveClaimsForUnpaidCorporateMembers = false;

  @Column(name = "individual_membership_year", nullable = false)
  private MembershipYear individualMembershipYear = FROM_JOIN_DATE;

  @Column(name = "corporate_membership_year")
  private MembershipYear corporateMembershipYear = FROM_YEAR_BEGINNING;

  public MembershipYear getIndividualMembershipYear() {
    return isNull(individualMembershipYear) ? FROM_JOIN_DATE : individualMembershipYear;
  }

  public MembershipYear getCorporateMembershipYear() {
    return isNull(corporateMembershipYear) ? FROM_YEAR_BEGINNING : corporateMembershipYear;
  }
}
