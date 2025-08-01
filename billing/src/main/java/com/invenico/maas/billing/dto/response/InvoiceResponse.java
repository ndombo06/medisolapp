package com.invenico.maas.billing.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.enums.InvoiceType;
import com.invenico.maas.members.dto.response.MemberSummary;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.PlanType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InvoiceResponse {

    private Long id;

    private InvoiceStatus status;

    private String invoiceFileName;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    private BigDecimal total;

    @JsonProperty("billedTo")
    private MemberSummary member;

    private String periodBilled;

    private String invoiceNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate invoicingDate;

    private String email;

    private Currency currency;

    private String memberNumber;

    private String memberName;

    private PlanType planName;

    private BigDecimal amount;

    private InvoiceType invoiceType;

}
