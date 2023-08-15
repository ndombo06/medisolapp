package com.invenico.maas.billing.jobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BillingScheduler {

    private final JobLauncher jobLauncher;

    private final Job individualBillingJob;

    private final Job corporateMemberBillingJob;

    public BillingScheduler(JobLauncher jobLauncher, Job individualBillingJob, Job corporateMemberBillingJob) {
        this.jobLauncher = jobLauncher;
        this.individualBillingJob = individualBillingJob;
        this.corporateMemberBillingJob = corporateMemberBillingJob;
    }

    @Scheduled(cron = "${cron.individual-billing-job}")
    public void runIndividualBillingJob() throws Exception {
        JobExecution execution = jobLauncher.run(
                individualBillingJob,
                new JobParametersBuilder().addLong("uniqueness", System.nanoTime()).toJobParameters()
        );
        log.info("Exit status: {}", execution.getStatus());
    }

    @Scheduled(cron = "${cron.corporate-billing-job}")
    public void runCorporateBillingJob() throws Exception {
        JobExecution execution = jobLauncher.run(
                corporateMemberBillingJob,
                new JobParametersBuilder().addLong("uniqueness", System.nanoTime()).toJobParameters()
        );
        log.info("Exit status: {}", execution.getStatus());
    }


}
