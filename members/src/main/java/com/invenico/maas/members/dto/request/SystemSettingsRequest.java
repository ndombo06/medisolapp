package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.enums.MembershipYear;
import lombok.Data;

@Data
public class SystemSettingsRequest {

    private int minimumEmployerPrincipalMembersForWaivingWaitingPeriod = 20;

    private boolean reserveClaimsForUnpaidIndividualMembers = false;

    private MembershipYear individualMembershipYear = MembershipYear.FROM_JOIN_DATE;

}
