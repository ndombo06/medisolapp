package com.invenico.maas.billing.dto.request;

import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Agent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collection;

@Data
public class CreatePayoutTransactionCommand {

    @NotNull(message = "Payments should be provided")
    private Collection<Payment> payments;

    @NotNull(message = "Agent should be provided")
    private Agent agent;

    @NotNull(message = "Currency code should be provided")
    private Currency currencyCode;

    public CreatePayoutTransactionCommand(@NotNull(message = "payment should be provided") Collection<Payment> payments,
                                          @NotNull(message = "Agent should be provided") Agent agent,
                                          @NotNull(message = "Currency code should be provided") Currency currencyCode) {
        this.payments = payments;
        this.agent = agent;
        this.currencyCode = currencyCode;
    }
}
