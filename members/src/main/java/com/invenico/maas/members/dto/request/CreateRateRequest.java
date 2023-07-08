package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateRateRequest {

    @JsonIgnore
    private Long id;

    @Min(0)
    private int minAge;

    @Min(0)
    private int maxAge;

    @Column(nullable = false)
    private BigDecimal price = BigDecimal.ZERO;

    @JsonIgnore
    private Long planId;

}
