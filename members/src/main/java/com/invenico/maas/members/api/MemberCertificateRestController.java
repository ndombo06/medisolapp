package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.service.MemberCertificateService;
import com.invenico.maas.usermanager.permissions.CanGenerateMemberCertificate;
import com.invenico.maas.usermanager.permissions.CanGenerateSmeCertificate;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class MemberCertificateRestController {

    private final MemberCertificateService memberCertificateService;

    @GetMapping("/member/certificates/generate")
    @CanGenerateMemberCertificate
    @Audit(resource = "Member Certificate", action = "Generate Member Certificate", actionType = ActionType.READ)
    public ResponseEntity<Resource> generateMemberCertificate(@RequestParam Long memberId) throws IOException {
        return memberCertificateService.generateMemberCertificate(memberId);
    }

    @GetMapping("/sme/certificates/generate")
    @CanGenerateSmeCertificate
    @Audit(resource = "Member Certificate", action = "Generate Member Certificate", actionType = ActionType.READ)
    public ResponseEntity<Resource> generateSmeCertificate(@RequestParam Long memberId) throws IOException {
        return memberCertificateService.generateSmeCertificate(memberId);
    }
}
