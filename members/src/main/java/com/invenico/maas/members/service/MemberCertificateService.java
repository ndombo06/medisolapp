package com.invenico.maas.members.service;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.reports.JasperReportDTO;
import com.invenico.maas.commons.reports.JasperReportGenerator;
import com.invenico.maas.commons.reports.ReportType;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberCertificateService {

    private final JasperReportGenerator jasperReportGenerator;

    private final MemberRepository memberRepository;

    public ResponseEntity<Resource> generateMemberCertificate(Long memberId) throws IOException {

        boolean isPrimaryMember = memberRepository.existsByIdAndRelationship(memberId, Relationship.SELF);

        if (!isPrimaryMember) {
            throw new InvalidRequestException("Member is not primary");
        }

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("memberId", memberId);
        parameters.put("logo", jasperReportGenerator.getLogo());
        val jasperReportDTO = JasperReportDTO.builder()
                .reportName("medical-certificate")
                .reportType(ReportType.PDF)
                .parameters(parameters)
                .build();
        return jasperReportGenerator.generate(jasperReportDTO);

    }
}
