package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.request.BiometricData;
import com.invenico.maas.members.dto.response.MemberBiometricsResponse;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberBiometrics;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MemberBiometricsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "memberId", source = "member.id")
    MemberBiometrics map(BiometricData biometricData, Member member);

    @Mapping(target = "biometricData", source = "biometricData")
    @Mapping(target = "numberOfBioRecords", qualifiedByName = "savedBiometricsCount", source = "biometricData")
    MemberBiometricsResponse map(Member member, List<MemberBiometrics> biometricData);

    @Named("savedBiometricsCount")
    default int savedBiometricsCount(List<MemberBiometrics> savedBiometrics) {
        return savedBiometrics != null ? savedBiometrics.size() : 0;
    }
}
