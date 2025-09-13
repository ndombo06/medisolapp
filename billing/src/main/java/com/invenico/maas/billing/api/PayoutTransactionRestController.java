package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.request.CompletePayoutTransactionCommand;
import com.invenico.maas.billing.dto.response.PayoutTransactionDTO;
import com.invenico.maas.billing.dto.response.PayoutTransactionResponse;
import com.invenico.maas.billing.service.PayoutTransactionService;
import com.invenico.maas.members.enums.Currency;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
public class PayoutTransactionRestController {

    private final PayoutTransactionService payoutTransactionService;

    @GetMapping("/v1/payout-transactions/{page}/{size}")
    public Page<PayoutTransactionResponse> findAllPayoutTransaction(@RequestParam(required = false) final String agentId,
                                                                    @PathVariable final int page, @PathVariable final int size,
                                                                    @RequestParam(value = "search", required = false) final String search) {
        return payoutTransactionService.findAll(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")), agentId, search);
    }

    @GetMapping("/v1/payout-transactions/{page}/{size}/agents")
    public Page<PayoutTransactionResponse> findAllPayoutTransactionByAgent(@PathVariable final int page,
                                                                           @PathVariable final int size) {
        return payoutTransactionService.findAllByAgent(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "created_date")));
    }

    @PostMapping("/v1/payout-transactions/complete")
    public PayoutTransactionResponse completeTransaction(@RequestBody final CompletePayoutTransactionCommand command) {
        return payoutTransactionService.completeTransaction(command);
    }

    @GetMapping("/v1/payout-transactions/outstandings")
    public Collection<PayoutTransactionDTO> computeOutstandingsPayouts() {
        return payoutTransactionService.computeOutstandingsPayouts();
    }

    @PostMapping("/v1/payout-transactions/agents/{agentId}/currency/{currencyCode}/create")
    public Collection<PayoutTransactionResponse> createPayoutTransactionByAgentAndCurrency(@PathVariable final String agentId,
                                                                                           @PathVariable final Currency currencyCode) {
        return payoutTransactionService.createPayoutTransactionByAgentAndCurrency(agentId, currencyCode);
    }
}
