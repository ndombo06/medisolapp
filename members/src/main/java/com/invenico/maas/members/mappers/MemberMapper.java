package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.model.Member;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MemberMapper {

    MemberProfileResponse map(final Member member);
}
