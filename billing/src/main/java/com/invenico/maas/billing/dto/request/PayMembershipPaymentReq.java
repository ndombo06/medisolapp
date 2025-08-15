package com.invenico.maas.billing.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayMembershipPaymentReq {

    private String memberNumber;

    private String invoiceNumber;
}
