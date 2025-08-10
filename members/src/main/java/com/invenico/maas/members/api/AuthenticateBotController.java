package com.invenico.maas.members.api;


import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.service.AuthenticateBotService;
import com.invenico.maas.security.jwt.AuthenticateBotRequest;
import com.invenico.maas.security.jwt.AuthenticationResponse;
import com.invenico.maas.security.jwt.VerifyBotOTPRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/authenticate/bot")
@RequiredArgsConstructor
@Slf4j
public class AuthenticateBotController {

    private final AuthenticateBotService authenticateBotService;

    @PostMapping("/authenticate/login")
    @Audit(resource = "Authentication", action = "Member Login", actionType = ActionType.UPDATE)
    public GenericResponse authenticateBotMember(@RequestBody @Valid AuthenticateBotRequest request) {
        return authenticateBotService.authenticateBotMember(request);
    }

    @PostMapping("/authenticate/verify")
    @Audit(resource = "Authentication", action = "Member Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse verifyOTP(@RequestBody @Valid VerifyBotOTPRequest request) {
        return authenticateBotService.verifyOTP(request);
    }
}
