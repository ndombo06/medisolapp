package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.request.UpgradeMemberToVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.model.Vendor;
import com.invenico.maas.members.service.VendorRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VendorMapper {

    @Mapping(target = "approvalDate", ignore = true)
    @Mapping(target = "remarks", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "member", ignore = true)
    @Mapping(target = "vendorStatus", ignore = true)
    @Mapping(target = "subscription", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    Vendor map(VendorRequestDto vendorRequestDto);

    @Mapping(target = "firstName", source = "member.firstName")
    @Mapping(target = "lastName", source = "member.surname")
    @Mapping(target = "email", source = "member.email")
    @Mapping(target = "username", source = "member.memberNumber")
    @Mapping(target = "middleName", ignore = true)
    @Mapping(target = "idNumber", source = "member.idNumber")
    @Mapping(target = "mobileNumber", source = "member.mobileNumber")
    @Mapping(target = "address", source = "member.physicalAddress")
    @Mapping(target = "memberNumber", source = "member.memberNumber")
    @Mapping(target = "gender", source = "member.gender")
    VendorResponse map(Vendor vendor);

    @Mapping(target = "approvalDate", ignore = true)
    @Mapping(target = "remarks", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vendorStatus", ignore = true)
    @Mapping(target = "subscription", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "member", ignore = true)
    Vendor map(UpgradeMemberToVendorRequest request);
}
