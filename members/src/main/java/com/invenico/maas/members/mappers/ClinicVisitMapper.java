package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.ClinicVisitResponse;
import com.invenico.maas.members.dto.response.ServiceOfferedResponse;
import com.invenico.maas.members.model.ClinicVisit;
import com.invenico.maas.members.model.ServiceOffered;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ClinicVisitMapper {

    @Mapping(source = "visit.member.memberNumber", target = "member.memberNumber")
    @Mapping(source = "visit.member.firstName", target = "member.firstName")
    @Mapping(source = "visit.member.surname", target = "member.lastName")
    @Mapping(source = "visit.serviceProvider.name", target = "serviceProvider.name")
    @Mapping(source = "visit.serviceProvider.physicalAddress", target = "serviceProvider.physicalAddress")
    ClinicVisitResponse toResponse(ClinicVisit visit);

    List<ServiceOfferedResponse> toServiceOfferedResponses(List<ServiceOffered> services);
}