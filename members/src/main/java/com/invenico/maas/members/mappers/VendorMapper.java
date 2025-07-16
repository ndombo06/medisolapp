package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.model.Vendor;
import com.invenico.maas.members.service.VendorRequestDto;
import com.invenico.maas.usermanager.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VendorMapper {

    @Mapping(target = "approvalDate", ignore = true)
    @Mapping(target = "remarks", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "vendorStatus", ignore = true)
    @Mapping(target = "subscription", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    Vendor map(VendorRequestDto vendorRequestDto);

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "username", source = "user.username")
    VendorResponse map(Vendor vendor);
}
