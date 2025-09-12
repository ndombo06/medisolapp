package com.invenico.maas.billing.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.PayoutStatus;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Agent;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PayoutTransactionResponse {

    private long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime dateTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    private String agentFirstName;

    private String agentLastName;

    private BigDecimal paymentAmount;

    private BigDecimal commissionAmount;

    private Currency currencyCode;

    private String completedBy;

    private String initiatedBy;

    private PayoutStatus status;

    private String transactionReference;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateMoneySettled;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime completedDate;
}
