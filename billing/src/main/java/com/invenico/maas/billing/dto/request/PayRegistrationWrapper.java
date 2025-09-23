package com.invenico.maas.billing.dto.request;

import com.invenico.maas.members.enums.PaymentType;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Member;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayRegistrationWrapper {

    private Member member;

    private String smeId;

    private BigDecimal feeAmount;

    private Currency feeCurrency;

    private PaymentType paymentType;
}
