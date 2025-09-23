package com.invenico.maas.billing.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class MemberBillingJobScheduler {

    private final JobLauncher jobLauncher;
    private final Job memberBillingJob;

    //@Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
   // @Scheduled(cron = "${cron.member-billing-job:0 30 0 * * *}")
    public void runMemberBillingJob() {
        try {
            log.info("Launching member billing job...");
            jobLauncher.run(
                    memberBillingJob,
                    new JobParametersBuilder()
                            .addLong("run.id", Instant.now().toEpochMilli())
                            .toJobParameters()
            );
        } catch (Exception e) {
            log.error("Failed to launch member billing job: {}", e.getMessage(), e);
        }
    }
}
