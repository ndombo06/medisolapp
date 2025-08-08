package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.CreateMemberBiometricDataRequest;
import com.invenico.maas.members.dto.request.VerifyMemberBiometricRequest;
import com.invenico.maas.members.dto.response.MemberBiometricsResponse;
import com.invenico.maas.members.dto.response.VerifyBiometricResponse;

public interface MemberBiometricsService {
    MemberBiometricsResponse addBiometricData(CreateMemberBiometricDataRequest request);

    VerifyBiometricResponse verifyBiometricData(VerifyMemberBiometricRequest request);
}
