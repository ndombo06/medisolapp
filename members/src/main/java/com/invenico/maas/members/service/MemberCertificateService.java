package com.invenico.maas.members.service;

import com.invenico.maas.commons.reports.JasperReportDTO;
import com.invenico.maas.commons.reports.JasperReportGenerator;
import com.invenico.maas.commons.reports.ReportType;
import lombok.val;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class MemberCertificateService {

    private final JasperReportGenerator jasperReportGenerator;

    public MemberCertificateService(JasperReportGenerator jasperReportGenerator) {
        this.jasperReportGenerator = jasperReportGenerator;
    }

    public ResponseEntity<Resource> generateMemberCertificate(Long memberId) throws IOException {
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
