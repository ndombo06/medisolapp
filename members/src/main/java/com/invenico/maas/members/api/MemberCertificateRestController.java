package com.invenico.maas.members.api;

import com.invenico.maas.members.service.MemberCertificateService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/v1/member/certificates")
public class MemberCertificateRestController {

    public final MemberCertificateService memberCertificateService;

    public MemberCertificateRestController(MemberCertificateService memberCertificateService) {
        this.memberCertificateService = memberCertificateService;
    }

    @GetMapping("/generate")
    public ResponseEntity<Resource> generateMemberCertificate(@RequestParam Long memberId) throws IOException {
        return memberCertificateService.generateMemberCertificate(memberId);
    }
}
