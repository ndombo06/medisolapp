package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.CompletePayoutTransactionCommand;
import com.invenico.maas.billing.dto.request.CreatePayoutTransactionCommand;
import com.invenico.maas.billing.dto.response.PayoutTransactionDTO;
import com.invenico.maas.billing.model.PayoutTransaction;
import com.invenico.maas.members.enums.Currency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface PayoutTransactionService {

    Page<PayoutTransaction> findAll(Pageable pageable, String agentId, String search);

    PayoutTransaction completeTransaction(CompletePayoutTransactionCommand command);

    PayoutTransaction createTransaction(CreatePayoutTransactionCommand command);

    Collection<PayoutTransactionDTO> computeOutstandingsPayouts();

    Page<PayoutTransaction> findAllByAgent(Pageable pageable);

    Collection<PayoutTransaction> createPayoutTransactionByAgentAndCurrency(String agentId, Currency currencyCode);
}
