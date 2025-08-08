package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.service.MemberCertificateService;

import java.io.IOException;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class MemberCertificateRestController {

    public final MemberCertificateService memberCertificateService;

    @GetMapping("/member/certificates/generate")
    @PreAuthorize("hasAnyAuthority('GENERATE_CERTIFICATE','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Certificate", action = "Generate Member Certificate", actionType = ActionType.READ)
    public ResponseEntity<Resource> generateMemberCertificate(@RequestParam Long memberId) throws IOException {
        return memberCertificateService.generateMemberCertificate(memberId);
    }

    @GetMapping("/vendor/certificates/generate")
    @PreAuthorize("hasAnyAuthority('GENERATE_CERTIFICATE', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Certificate", action = "Generate Member Certificate", actionType = ActionType.READ)
    public ResponseEntity<Resource> generateVendorCertificate(@RequestParam Long memberId) throws IOException {
        return memberCertificateService.generateVendorCertificate(memberId);
    }


}
