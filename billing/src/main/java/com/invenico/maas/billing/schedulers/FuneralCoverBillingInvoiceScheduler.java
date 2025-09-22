package com.invenico.maas.billing.schedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class FuneralCoverBillingInvoiceScheduler {

    private final SchedulerService schedulerService;

    @Scheduled(cron = "${cron.funeral-cover-billing-job:0 30 2 * * *}") // Daily at 02:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("Starting funeral cover billing cycle invoice generation...");

        final LocalDate today = LocalDate.now();
        schedulerService.processFuneralCoverMembers(today);

        log.info("Funeral cover billing cycle invoice generation completed.");
    }
}
