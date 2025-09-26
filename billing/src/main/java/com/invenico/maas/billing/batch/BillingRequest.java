package com.invenico.maas.billing.batch;

import com.invenico.maas.members.model.Member;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BillingRequest {
    private final Member member;
    private final String billingPeriodKey;
}
