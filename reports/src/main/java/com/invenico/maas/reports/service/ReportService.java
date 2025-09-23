package com.invenico.maas.reports.service;

import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.members.enums.PaymentType;
import com.invenico.maas.commons.reports.ReportType;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.SmeStatus;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

public interface ReportService {
    ResponseEntity<Resource> generateClinicReport(ReportType type, AgentStatus status, LocalDate fromDate, LocalDate toDate);

    ResponseEntity<Resource> generateSmesReport(ReportType type, SmeStatus status, LocalDate fromDate, LocalDate toDate);

    ResponseEntity<Resource> generateMembersReport(ReportType type, MemberStatus status, LocalDate fromDate, LocalDate toDate);

    ResponseEntity<Resource> generateVisitsReport(ReportType type, LocalDate fromDate, LocalDate toDate);

    ResponseEntity<Resource> generateAgentsReport(ReportType type, AgentStatus status, LocalDate fromDate, LocalDate toDate);

    ResponseEntity<Resource> generatePaymentsReport(ReportType type, LocalDate fromDate, LocalDate toDate,
                                                    PaymentType paymentType, PaymentStatus paymentStatus,
                                                    Long serviceProviderId, String customerType);

    ResponseEntity<Resource>  generateMembersWithFuneralCoverReport(ReportType type, LocalDate startDate, LocalDate endDate,
                                                               MemberStatus status);
}
