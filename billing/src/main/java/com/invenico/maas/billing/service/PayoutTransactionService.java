package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.CompletePayoutTransactionCommand;
import com.invenico.maas.billing.dto.request.CreatePayoutTransactionCommand;
import com.invenico.maas.billing.dto.response.PayoutTransactionDTO;
import com.invenico.maas.billing.dto.response.PayoutTransactionResponse;
import com.invenico.maas.members.enums.Currency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface PayoutTransactionService {

    Page<PayoutTransactionResponse> findAll(Pageable pageable, String agentId, String search);

    PayoutTransactionResponse completeTransaction(CompletePayoutTransactionCommand command);

    PayoutTransactionResponse createTransaction(CreatePayoutTransactionCommand command);

    Collection<PayoutTransactionDTO> computeOutstandingsPayouts();

    Page<PayoutTransactionResponse> findAllByAgent(Pageable pageable);

    Collection<PayoutTransactionResponse> createPayoutTransactionByAgentAndCurrency(String agentId, Currency currencyCode);
}
