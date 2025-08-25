package com.invenico.maas.billing.schedulers;


import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.service.PaymentService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckPaymentStatusScheduler {

    private final PaymentService paymentService;
    private final PaymentClient paymentClient;
    private final EntityManager entityManager;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void checkPaymentStatus() {
        int pageNumber = 0;
        int pageSize = 50;
        Page<Payment> pendingPayments;

        do {
            log.info("Checking payment status (page {}, size {})...", pageNumber, pageSize);

            pendingPayments = paymentService.findAllPendingPayments(PageRequest.of(pageNumber, pageSize));

            if (!pendingPayments.hasContent()) {
                break;
            }

            for (final Payment payment : pendingPayments.getContent()) {
                try {
                    log.info("Checking payment ref: {}", payment.getTransactionReference());
                    final PaymentStatusResponse response = paymentClient.checkStatus(payment.getTransactionReference());
                    paymentService.processPaymentResponse(response, payment.getTransactionReference());
                } catch (final Exception e) {
                    log.error("Failed for ref: {}", payment.getTransactionReference(), e);
                }
            }

            entityManager.clear();

            pageNumber++;
        } while (pendingPayments.hasNext());
    }
}
