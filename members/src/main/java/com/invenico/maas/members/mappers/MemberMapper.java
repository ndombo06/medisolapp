package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberResponse;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.SmeMember;
import com.invenico.maas.members.dto.request.SmeRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MemberMapper {

    @Mapping(target = "plan.id", source = "member.plan.id")
    @Mapping(target = "plan.currency", source = "member.plan.currency")
    @Mapping(target = "plan.visitLimit", source = "member.plan.visitLimit")
    @Mapping(target = "plan.billingCycle", source = "member.plan.billingCycle")
    @Mapping(target = "benefits", ignore = true)
    @Mapping(target = "plan.name", source = "member", qualifiedByName = "getPlanName")
    MemberProfileResponse map(final Member member);

    @Mapping(target = "plan.id", source = "member.plan.id")
    @Mapping(target = "plan.currency", source = "member.plan.currency")
    @Mapping(target = "plan.visitLimit", source = "member.plan.visitLimit")
    @Mapping(target = "plan.billingCycle", source = "member.plan.billingCycle")
    @Mapping(target = "plan.name", source = "member", qualifiedByName = "getPlanName")
    @Mapping(target = "vendorDetails", ignore = true)
    MemberResponse toResponse(Member member);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "serviceProvider", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "preExistingCondition", ignore = true)
    @Mapping(target = "idFrontImageFileName", ignore = true)
    @Mapping(target = "idBackImageFileName", ignore = true)
    @Mapping(target = "memberImageFileName", ignore = true)
    @Mapping(target = "previousMembershipSchemes", ignore = true)
    @Mapping(target = "nextBillingDate", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "plan", ignore = true)
    @Mapping(target = "terminationDetails", ignore = true)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "remainingVisits", ignore = true)
    @Mapping(target = "lastResetDate", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "memberNumber", ignore = true)
    @Mapping(target = "surname", source = "lastName")
    @Mapping(target = "physicalAddress", source = "address")
    @Mapping(target = "relationship", constant = "SELF")
    @Mapping(target = "householdHead", ignore = true)
    @Mapping(target = "joinDate", ignore = true)
    @Mapping(target = "deceasedDate", ignore = true)
    @Mapping(target = "upgradedFromDependent", ignore = true)
    @Mapping(target = "upgradeDate", ignore = true)
    @Mapping(target = "cashFuneralCover", ignore = true)
    @Mapping(target = "nextFuneralCoverBillingDate", ignore = true)
    @Mapping(target = "nextSmeBillingDate", ignore = true)
    Member map(SmeRequestDto request);

    @Mapping(target = "id", source = "member.id")
    @Mapping(target = "vendorDetails", source = "smeMember")
    @Mapping(target = "plan.id", source = "member.plan.id")
    @Mapping(target = "plan.currency", source = "member.plan.currency")
    @Mapping(target = "plan.visitLimit", source = "member.plan.visitLimit")
    @Mapping(target = "plan.billingCycle", source = "member.plan.billingCycle")
    @Mapping(target = "plan.name", source = "member", qualifiedByName = "getPlanName")
    MemberResponse toResponse(Member member, SmeMember smeMember);

    @Named("getPlanName")
    default String getPlanName(Member member) {
        return member.getPlan() != null ? member.getPlan().getName().getDesc() : null;
    }
}
