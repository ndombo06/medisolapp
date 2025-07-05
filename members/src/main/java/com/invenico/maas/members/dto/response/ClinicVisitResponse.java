package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ClinicVisitResponse {
    private String id;
    private LocalDateTime visitDate;
    private BigDecimal totalCost;
    private MemberSummary member;
    private Currency currencyCode;
    private int visitNumber;
    private ServiceProviderSummary serviceProvider;
    private List<ServiceOfferedResponse> services;
}