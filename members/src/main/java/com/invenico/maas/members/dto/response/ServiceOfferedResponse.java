package com.invenico.maas.members.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceOfferedResponse {
    private String serviceName;
    private String description;
    private BigDecimal cost;
}