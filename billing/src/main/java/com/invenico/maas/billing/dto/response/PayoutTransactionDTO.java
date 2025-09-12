package com.invenico.maas.billing.dto.response;

import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.enums.Currency;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PayoutTransactionDTO {

    private AgentResponse agent;

    @Column(precision = 10, scale = 2)
    private BigDecimal paymentAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal commissionAmount;

    private Currency currencyCode;
}
