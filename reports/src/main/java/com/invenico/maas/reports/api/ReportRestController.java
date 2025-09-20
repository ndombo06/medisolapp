package com.invenico.maas.reports.api;

import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.commons.reports.ReportType;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.SmeStatus;
import com.invenico.maas.reports.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/reports")
public class ReportRestController {

    private final ReportService reportService;

    @GetMapping("/clinics")
    public ResponseEntity<Resource> generateClinicReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam AgentStatus status,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generateClinicReport(type, status, fromDate, toDate);
    }

    @GetMapping("/agents")
    public ResponseEntity<Resource> generateAgentsReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam AgentStatus status,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generateAgentsReport(type, status, fromDate, toDate);
    }

    @GetMapping("/members")
    public ResponseEntity<Resource> generateMembersReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam MemberStatus status,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generateMembersReport(type, status, fromDate, toDate);
    }

    @GetMapping("/smes")
    public ResponseEntity<Resource> generateSmesReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam SmeStatus status,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generateSmesReport(type, status, fromDate, toDate);
    }

    @GetMapping("/visits")
    public ResponseEntity<Resource> generateVisitsReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generateVisitsReport(type, fromDate, toDate);
    }

    @GetMapping("/payments")
    public ResponseEntity<Resource> generatePaymentsReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam(required = false) PaymentType paymentType,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) Long serviceProviderId,
            @RequestParam(required = false) String customerType,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fromDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate toDate) {
        return reportService.generatePaymentsReport(type, fromDate, toDate, paymentType,
                paymentStatus, serviceProviderId, customerType);
    }

    @GetMapping("/members/funeral-cover")
    public ResponseEntity<Resource>  generateMembersWithFuneralCoverReport(
            @RequestParam(defaultValue = "XLSX") ReportType type,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate endDate,
            @RequestParam(required = false) MemberStatus status) {
        return reportService.generateMembersWithFuneralCoverReport(type, startDate, endDate, status);
    }
}
