package com.invenico.maas.billing.dto.response;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class InvoiceSummaryResponse {

    private Long id;

    private InvoiceStatus status;

    private BigDecimal total;

    private String periodBilled;

    private Currency currency;

    private String invoiceNumber;

}

