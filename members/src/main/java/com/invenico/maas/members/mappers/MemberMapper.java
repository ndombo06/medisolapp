package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.request.CreateDependentRequest;
import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.model.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MemberMapper {

    @Mapping(target = "benefits", ignore = true)
    MemberProfileResponse map(final Member member);
}
