package com.invenico.maas.billing.schedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemberBillingInvoiceScheduler {

    private final SchedulerService schedulerService;

    @Scheduled(cron = "${cron.member-billing-job:0 30 0 * * *}") // Daily at 12:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("Starting member billing cycle invoice generation...");

        final LocalDate today = LocalDate.now();
        schedulerService.processActiveMembers(today);

        log.info("Billing cycle invoice generation completed.");
    }
}
