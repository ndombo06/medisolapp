package com.invenico.maas.billing.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.members.dto.response.MemberSummary;
import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    private List<InvoiceItemResponse> invoiceItems;

    private MemberSummary member;

    private String periodBilled;

    private String invoiceNumber;

    private String billedTo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate invoicingDate;

    private String email;

    private Currency currency;
}
