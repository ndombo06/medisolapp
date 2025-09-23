package com.invenico.maas.billing.dto.response;

import com.invenico.maas.members.enums.PaymentType;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RegistrationFeeResponse {
    private BigDecimal amount;
    private Currency currency;
    private PaymentType paymentType;
    private boolean paid;
}
