package com.invenico.maas.billing.dto.response;

import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.billing.enums.SettlementStatus;
import com.invenico.maas.members.dto.response.MemberSummary;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PaymentResponse {

    private Long id;

    private InvoiceSummaryResponse invoice;

    private MemberSummary member;

    private BigDecimal amount;

    private LocalDate paymentDate;

    private PaymentMethod paymentMethod;

    private Currency currency;

    private PaymentStatus paymentStatus;

    private String gatewayTransactionReference;

    private String transactionReference;

    private String paymentUrl;

    private PaymentType paymentType;

    private SettlementStatus settlementStatus;

    private Long payoutId;

}
