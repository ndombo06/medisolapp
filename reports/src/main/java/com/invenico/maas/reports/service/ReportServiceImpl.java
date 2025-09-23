package com.invenico.maas.reports.service;

import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.members.enums.PaymentType;
import com.invenico.maas.commons.reports.JasperReportDTO;
import com.invenico.maas.commons.reports.JasperReportGenerator;
import com.invenico.maas.commons.reports.ReportType;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.SmeStatus;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final String CLINIC_REPORT_NAME = "clinic_report";
    private static final String MEMBER_REPORT_NAME = "member_report";
    private static final String SMES_REPORT_NAME = "smes_report";
    private static final String VISIT_REPORT_NAME = "visit_report";
    private static final String AGENT_REPORT_NAME = "agent_report";
    private static final String PAYMENT_REPORT_NAME = "payment_report";
    private static final String CASH_FUNERAL_COVER_REPORT_NAME = "cash_funeral_cover_members";

    private final JasperReportGenerator jasperReportGenerator;

    @Override
    public ResponseEntity<Resource> generateClinicReport(ReportType type, AgentStatus status, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = setParameters(fromDate, toDate);
        parameters.put("status", status.name());

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(CLINIC_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generateSmesReport(ReportType type, SmeStatus status, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = setParameters(fromDate, toDate);
        parameters.put("status", status.name());

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(SMES_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generateMembersReport(ReportType type, MemberStatus status, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = setParameters(fromDate, toDate);
        parameters.put("status", status.name());

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(MEMBER_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generateVisitsReport(ReportType type, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = setParameters(fromDate, toDate);

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(VISIT_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generateAgentsReport(ReportType type, AgentStatus status, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = setParameters(fromDate, toDate);
        parameters.put("status", status.name());

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(AGENT_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generatePaymentsReport(ReportType type, LocalDate fromDate,
                                                           LocalDate toDate,
                                                           PaymentType paymentType,
                                                           PaymentStatus paymentStatus,
                                                           Long serviceProviderId, String customerType) {
        final Map<String, Object> parameters = setParameters(fromDate, toDate);
        parameters.put("paymentStatus", paymentStatus == null ? null : paymentStatus.name());
        parameters.put("providerId", serviceProviderId);
        parameters.put("groupName", StringUtils.isBlank(customerType) ? null : customerType);
        parameters.put("paymentType", paymentType == null ? null : paymentType.name());

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(PAYMENT_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    @Override
    public ResponseEntity<Resource> generateMembersWithFuneralCoverReport(ReportType type, LocalDate startDate, LocalDate endDate,
                                                                          MemberStatus status) {
        Map<String, Object> parameters = setParameters(startDate, endDate);
        parameters.put("status", status != null ? status.name() : null);

        val jasperReportDTO = JasperReportDTO.builder()
                .reportName(CASH_FUNERAL_COVER_REPORT_NAME)
                .reportType(type)
                .parameters(parameters)
                .build();

        return jasperReportGenerator.generate(jasperReportDTO);
    }

    public static Map<String, Object> setParameters(LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("startDate", Timestamp.valueOf(fromDate.atStartOfDay()));
        parameters.put("endDate", Timestamp.valueOf(toDate.atTime(LocalTime.MAX)));
        return parameters;
    }
}

