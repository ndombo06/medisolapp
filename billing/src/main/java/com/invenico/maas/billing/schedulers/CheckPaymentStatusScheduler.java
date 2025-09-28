package com.invenico.maas.billing.schedulers;


import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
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

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    @SchedulerLock(name = "checkPaymentStatusTask",
            lockAtLeastFor = "PT30S",
            lockAtMostFor = "PT2M")
    public void checkPaymentStatus() {
        int pageNumber = 0;
        int pageSize = 50;
        Page<String> pendingPayments;

        do {
            log.info("Checking payment status (page {}, size {})...", pageNumber, pageSize);

            pendingPayments = paymentService.findAllPendingPayments(PageRequest.of(pageNumber, pageSize));

            if (!pendingPayments.hasContent()) {
                break;
            }

            for (final String transactionRef : pendingPayments.getContent()) {
                try {
                    log.info("Checking payment ref: {}", transactionRef);
                    final PaymentStatusResponse response = paymentClient.checkStatus(transactionRef);
                    paymentService.processPaymentResponse(response, transactionRef);
                } catch (final Exception e) {
                    log.error("Failed for ref: {}", transactionRef, e);
                }
            }

            pageNumber++;
        } while (pendingPayments.hasNext());
    }
}
