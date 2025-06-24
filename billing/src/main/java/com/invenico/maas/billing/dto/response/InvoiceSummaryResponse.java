package com.invenico.maas.billing.dto.response;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;


@Data
public class InvoiceSummaryResponse {

    private Long id;

    private InvoiceStatus status;

    private BigDecimal total;

    private YearMonth monthBilled;

    private Currency currency;

}

