package com.invenico.maas.claims.models;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Lob;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Embeddable
public class ClaimProcessResult {

    private BigDecimal shortfall;

    private BigDecimal reward;

    @Lob
    private String reason;
}
