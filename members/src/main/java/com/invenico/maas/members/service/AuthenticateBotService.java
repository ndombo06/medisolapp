package com.invenico.maas.members.service;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.security.jwt.AuthenticateBotRequest;
import com.invenico.maas.security.jwt.AuthenticationResponse;
import com.invenico.maas.security.jwt.VerifyBotOTPRequest;

public interface AuthenticateBotService {
    GenericResponse authenticateBotMember(AuthenticateBotRequest request);

    AuthenticationResponse verifyOTP(VerifyBotOTPRequest request);
}
