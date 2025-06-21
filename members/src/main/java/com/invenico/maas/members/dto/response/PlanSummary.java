package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlanSummary {
    private String name;

    private Currency currency;

    private BigDecimal globalLimit;
}
