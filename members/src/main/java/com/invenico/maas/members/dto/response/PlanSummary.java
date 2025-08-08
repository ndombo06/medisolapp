package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

@Data
public class PlanSummary {
    private Long id;

    private String name;

    private Currency currency;

    private int visitLimit;

    private BillingCycle billingCycle;

}
