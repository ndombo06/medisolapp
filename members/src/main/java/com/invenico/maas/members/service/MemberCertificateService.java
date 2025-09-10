package com.invenico.maas.members.service;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.reports.JasperReportDTO;
import com.invenico.maas.commons.reports.JasperReportGenerator;
import com.invenico.maas.commons.reports.ReportType;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.SmeMember;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.repository.SmeRepository;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import static com.invenico.maas.members.enums.SmeStatus.ACTIVE;

@Component
@RequiredArgsConstructor
public class MemberCertificateService {

    private final JasperReportGenerator jasperReportGenerator;

    private final MemberRepository memberRepository;

    private final SmeRepository smeRepository;

    public ResponseEntity<Resource> generateMemberCertificate(Long memberId) throws IOException {

        final boolean isPrimaryMember = memberRepository.existsByIdAndRelationship(memberId, Relationship.SELF);

        if (!isPrimaryMember) {
            throw new InvalidRequestException("Member is not primary");
        }

        final Map<String, Object> parameters = new HashMap<>();
        parameters.put("memberId", memberId);
        parameters.put("logo", jasperReportGenerator.getLogo());
        val jasperReportDTO = JasperReportDTO.builder()
                .reportName("medical-certificate")
                .reportType(ReportType.PDF)
                .parameters(parameters)
                .build();
        return jasperReportGenerator.generate(jasperReportDTO);

    }

    public ResponseEntity<Resource> generateSmeCertificate(final Long memberId) throws IOException {
        final SmeMember smeMember = smeRepository.findByMemberId(memberId)
                .orElseThrow(() -> new InvalidRequestException("Sme does not exist"));

        if (ACTIVE != smeMember.getVendorStatus()) {
            throw new InvalidRequestException("Sme status is not ACTIVE");
        }

        final Map<String, Object> parameters = new HashMap<>();
        parameters.put("smeId", smeMember.getMember().getId());
        parameters.put("logo", jasperReportGenerator.getLogo());
        val jasperReportDTO = JasperReportDTO.builder()
                .reportName("vendor-certificate")
                .reportType(ReportType.PDF)
                .parameters(parameters)
                .build();
        return jasperReportGenerator.generate(jasperReportDTO);
    }
}
