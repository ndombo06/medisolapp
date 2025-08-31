package com.invenico.maas.security.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.security.jwt.AuthenticationRequest;
import com.invenico.maas.security.jwt.AuthenticationResponse;
import com.invenico.maas.security.jwt.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.invenico.maas.usermanager.model.SystemGroups.*;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationRestController {

    private final AuthenticationService authenticationService;

    @PostMapping("/authenticate")
    @Audit(resource = "Authentication", action = "User Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse authenticate(@RequestBody @Valid AuthenticationRequest request) {
        return authenticationService.authenticateUser(request, List.of(ADMIN.name(), SUPER_ADMIN.name()));
    }

    @PostMapping("/authenticate/service-providers")
    @Audit(resource = "Authentication", action = "User Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse authenticateServiceProvider(@RequestBody @Valid AuthenticationRequest request) {
        return authenticationService.authenticateUser(request, List.of(CLERK.name(), SISTER_IN_CHARGE.name()));
    }

    @PostMapping("/authenticate/member")
    @Audit(resource = "Authentication", action = "Member Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse authenticateMember(@RequestBody @Valid AuthenticationRequest request) {
        return authenticationService.authenticateUser(request, List.of(MEMBER.name(), SME.name()));
    }

    @PostMapping("/authenticate/agent")
    @Audit(resource = "Authentication", action = "Agent Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse authenticateAgent(@RequestBody @Valid AuthenticationRequest request) {
        return authenticationService.authenticateUser(request, List.of(AGENT.name()));
    }
}
