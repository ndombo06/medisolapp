package com.invenico.maas.members.mappers;

import com.invenico.maas.members.clients.RegisterSubscriberReq;
import com.invenico.maas.members.model.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WalletMapper {

    @Mapping(target = "lastName", source = "surname")
    @Mapping(target = "mobile", source = "mobileNumber")
    @Mapping(target = "dateOfBirth", source = "dob")
    @Mapping(target = "source", ignore = true)
    RegisterSubscriberReq map(Member member);
}
