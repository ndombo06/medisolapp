package com.invenico.maas.billing.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CompletePayoutTransactionCommand {

    @NotNull(message = "Payout transaction id should be provided")
    public Long payoutTransactionId;

    private String transactionReference;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    @NotNull(message = "Date the transaction was paid should be provided")
    private LocalDate dateMoneySettled;
}
