package com.invenico.maas.billing.schedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmeBillingInvoiceScheduler {

    private final SchedulerService schedulerService;

    @Scheduled(cron = "${cron.sme-billing-job:0 30 1 * * *}") // Daily at 01:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("Starting SME billing cycle invoice generation...");

        final LocalDate today = LocalDate.now();
        schedulerService.processActiveSmes(today);

        log.info("SME billing cycle invoice generation completed.");
    }
}
