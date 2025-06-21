package com.invenico.maas.billing.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingScheduler {

    private final JobLauncher jobLauncher;

    private final Job memberBillingJob;

    @Scheduled(cron = "${cron.member-billing-job}")
    public void runMemberBillingJob() throws Exception {
        JobExecution execution = jobLauncher.run(
                memberBillingJob,
                new JobParametersBuilder().addLong("uniqueness", System.nanoTime()).toJobParameters()
        );
        log.info("Exit status: {}", execution.getStatus());
    }
}
