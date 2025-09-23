package com.invenico.maas.billing.batch;

import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.model.Member;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MemberBillingRequest {
    private final Member member;
    private final InvoiceType invoiceType;
    private final String billingPeriodKey;
}
