package com.invenico.maas.billing.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.InvoiceStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Data
public class InvoiceResponse {

    private Long id;

    private InvoiceStatus status;

    private String invoiceFileName;

    private BigDecimal subTotal;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    private BigDecimal total;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM", locale = "en_ZW", timezone = "Africa/Harare")
    private YearMonth monthBilled;

    private List<InvoiceItemResponse> invoiceItems;
}
