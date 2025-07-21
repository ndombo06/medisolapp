package com.invenico.maas.members.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClinicVisitResponse {
    private String id;
    private LocalDateTime visitDate;
    private String reason;
    private MemberSummary member;
    private int visitNumber;
    private ServiceProviderSummary serviceProvider;
}