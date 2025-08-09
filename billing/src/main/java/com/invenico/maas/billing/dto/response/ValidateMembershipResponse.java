package com.invenico.maas.billing.dto.response;

import com.invenico.maas.members.enums.Currency;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ValidateMembershipResponse {
    private String memberNumber;
    private String name;
    private String invoiceNumber;
    private Currency currency;
    private BigDecimal amount;
}
