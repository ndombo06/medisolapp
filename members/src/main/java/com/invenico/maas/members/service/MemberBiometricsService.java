package com.invenico.maas.members.service;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateMemberBiometricDataRequest;
import com.invenico.maas.members.dto.request.VerifyMemberBiometricRequest;
import com.invenico.maas.members.dto.response.MemberBiometricsResponse;

public interface MemberBiometricsService {
    MemberBiometricsResponse addBiometricData(CreateMemberBiometricDataRequest request);

    GenericResponse verifyBiometricData(VerifyMemberBiometricRequest request);
}
