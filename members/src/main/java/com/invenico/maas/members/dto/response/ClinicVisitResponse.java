package com.invenico.maas.members.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ClinicVisitResponse {
    private String id;
    private LocalDate visitDate;
    private BigDecimal totalCost;
    private MemberSummary member;
    private ServiceProviderSummary serviceProvider;
    private List<ServiceOfferedResponse> services;
}