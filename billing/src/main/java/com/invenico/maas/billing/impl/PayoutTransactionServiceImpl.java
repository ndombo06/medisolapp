package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.request.CompletePayoutTransactionCommand;
import com.invenico.maas.billing.dto.request.CreatePayoutTransactionCommand;
import com.invenico.maas.billing.dto.response.PayoutTransactionDTO;
import com.invenico.maas.billing.dto.response.PayoutTransactionResponse;
import com.invenico.maas.billing.enums.PayoutStatus;
import com.invenico.maas.billing.events.PayoutTransactionCompletionEvent;
import com.invenico.maas.billing.events.PayoutTransactionCreatedEvent;
import com.invenico.maas.billing.mappers.PayoutTransactionMapper;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.model.PayoutTransaction;
import com.invenico.maas.billing.repository.PayoutTransactionRepository;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.billing.service.PayoutTransactionService;
import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.mappers.AgentMapper;
import com.invenico.maas.members.model.Agent;
import com.invenico.maas.members.service.AgentService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayoutTransactionServiceImpl implements PayoutTransactionService {

    private final PayoutTransactionRepository payoutTransactionRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final AgentService agentService;

    private final PaymentService paymentService;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final AgentMapper agentMapper;

    private final SystemConfigsRepository systemConfigsRepository;

    private final PayoutTransactionMapper payoutTransactionMapper;

    @Override
    public Page<PayoutTransactionResponse> findAll(Pageable pageable, String agentId, String search) {
        Specification<PayoutTransaction> spec = Specification.where(null);

        if (StringUtils.hasText(agentId)) {
            spec = spec.and(agentId(agentId));
        }

        if (StringUtils.hasText(search)) {
            spec = spec.and(new CustomSpecificationTemplateImplBuilder<PayoutTransaction>()
                    .buildSpecification(search));
        }

        return payoutTransactionRepository.findAll(spec, pageable)
                .map(payoutTransactionMapper::map);
    }

    @Override
    public Page<PayoutTransactionResponse> findAllByAgent(Pageable pageable) {
        return payoutTransactionRepository.findAllByAgentUsername(authenticatedUserUtil.getUsername(), pageable)
                .map(payoutTransactionMapper::map);
    }

    @Override
    public PayoutTransactionResponse completeTransaction(final CompletePayoutTransactionCommand command) {

        validate(command);

        val payoutTransaction = findById(command.getPayoutTransactionId());

        payoutTransaction.setDateMoneySettled(command.getDateMoneySettled());
        payoutTransaction.setCompletedDate(LocalDateTime.now());
        payoutTransaction.setInitiatedBy(authenticatedUserUtil.getUsername());
        payoutTransaction.setTransactionReference(command.getTransactionReference());
        payoutTransaction.setStatus(PayoutStatus.COMPLETED);

        val completedTransaction = payoutTransactionRepository.save(payoutTransaction);

        log.debug("### Completed payout transaction with id {}", completedTransaction.getId());

        val event = new PayoutTransactionCompletionEvent(this, completedTransaction);

        applicationEventPublisher.publishEvent(event);

        return payoutTransactionMapper.map(completedTransaction);

    }

    @Override
    public PayoutTransactionResponse createTransaction(CreatePayoutTransactionCommand command) {

        val payments = command.getPayments();

        val currencyCode = command.getCurrencyCode();

        val totalAmount = payments.stream()
                .map(Payment::getAmount)
                .reduce(new BigDecimal(0), (BigDecimal::add));

        val payoutTransaction = new PayoutTransaction();

        payoutTransaction.setCurrencyCode(currencyCode);
        payoutTransaction.setPaymentAmount(totalAmount);
        payoutTransaction.setAgent(command.getAgent());
        payoutTransaction.setDateTime(LocalDateTime.now());
        payoutTransaction.setCommissionAmount(calculateCommission(totalAmount));
        payoutTransaction.setStatus(PayoutStatus.IN_PROGRESS);

        val savedPayoutTransaction = payoutTransactionRepository.save(payoutTransaction);

        log.debug("### Created new payout transaction");

        val newPayoutTransactionCreatedEvent = new PayoutTransactionCreatedEvent(this, savedPayoutTransaction.getId(), payments);

        applicationEventPublisher.publishEvent(newPayoutTransactionCreatedEvent);

        return payoutTransactionMapper.map(savedPayoutTransaction);
    }

    private BigDecimal calculateCommission(final BigDecimal totalAmount) {
        final BigDecimal percentRate = BigDecimal.valueOf(Double.parseDouble(systemConfigsRepository.findValueByParameter(Parameters.AGENT_COMMISSION_PERCENT_RATE)
                .orElse("0")));

        final BigDecimal fixedRate = BigDecimal.valueOf(Double.parseDouble(systemConfigsRepository.findValueByParameter(Parameters.AGENT_COMMISSION_FIXED_RATE)
                .orElse("0")));

        final BigDecimal percentCommission = totalAmount
                .multiply(percentRate)
                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);

        return percentCommission.add(fixedRate);

    }

    @Override
    public Collection<PayoutTransactionDTO> computeOutstandingsPayouts() {

        val allPayments = paymentService.findAgentDuePayments();

        final Map<Agent, Map<Currency, List<Payment>>> groupedPayments = allPayments.parallelStream()
                .collect(Collectors.groupingBy(Payment::getAgent,
                        Collectors.groupingBy(Payment::getCurrency)));

        final Collection<PayoutTransactionDTO> payoutTransactions = new ArrayList<>();

        groupedPayments.forEach((agent, groupedByCurrency) ->
                groupedByCurrency.forEach((currencyCode, payments) -> {

                    val totalAmount = payments.stream()
                            .map(Payment::getAmount)
                            .reduce(new BigDecimal(0), (BigDecimal::add));

                    val payoutTransaction = new PayoutTransactionDTO();

                    payoutTransaction.setCurrencyCode(currencyCode);
                    payoutTransaction.setPaymentAmount(totalAmount);
                    payoutTransaction.setCommissionAmount(calculateCommission(totalAmount));
                    payoutTransaction.setAgent(agentMapper.map(agent));

                    payoutTransactions.add(payoutTransaction);

                }));
        return payoutTransactions;
    }

    @Override
    public Collection<PayoutTransactionResponse> createPayoutTransactionByAgentAndCurrency(String agentId, Currency currencyCode) {

        val agent = agentService.findById(agentId);

        val payments = paymentService.findDuePaymentsByAgentIdAndCurrency(agentId, currencyCode);

        final Collection<PayoutTransactionResponse> payoutTransactions = new ArrayList<>();

        val createPayoutTransactionCommand = new CreatePayoutTransactionCommand(payments,
                agent, currencyCode);

        val payoutTransaction = createTransaction(createPayoutTransactionCommand);

        payoutTransactions.add(payoutTransaction);

        return payoutTransactions;
    }

    public PayoutTransaction findById(Long id) {
        return payoutTransactionRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Payout transaction with id " + id + " not found"));
    }

    private Specification<PayoutTransaction> agentId(String agentId) {
        return (root, query, builder) -> builder
                .equal(root.get("agent").get("id"), agentId);
    }


}
