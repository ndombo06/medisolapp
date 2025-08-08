package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.CreateMemberBiometricDataRequest;
import com.invenico.maas.members.dto.request.VerifyMemberBiometricRequest;
import com.invenico.maas.members.dto.response.MemberBiometricsResponse;
import com.invenico.maas.members.dto.response.VerifyBiometricResponse;
import com.invenico.maas.members.service.MemberBiometricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/members/biometrics")
public class MemberBiometricsRestController {

    private final MemberBiometricsService memberBiometricsService;

    @PostMapping("/enrol")
    @PreAuthorize("hasAnyAuthority('ENROL_BIOMETRIC', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Biometrics", action = "Enrol Biometric Data", actionType = ActionType.CREATE)
    public MemberBiometricsResponse addBiometricData(@RequestBody CreateMemberBiometricDataRequest request) {
        return memberBiometricsService.addBiometricData(request);
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyAuthority('VERIFY_BIOMETRIC', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Biometrics", action = "Verify Biometric Data", actionType = ActionType.READ)
    public VerifyBiometricResponse verifyBiometricData(@RequestBody VerifyMemberBiometricRequest request) {
        return memberBiometricsService.verifyBiometricData(request);
    }
}
