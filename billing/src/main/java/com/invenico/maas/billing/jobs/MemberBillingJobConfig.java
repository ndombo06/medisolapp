package com.invenico.maas.billing.jobs;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import jakarta.persistence.EntityManagerFactory;

import java.util.Collections;
import javax.sql.DataSource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class MemberBillingJobConfig {

    public static final String MEMBER_TASKLET_STEP = "memberTaskletStep";

    private static final String MEMBER_JOB_NAME = "memberBillingJob";

    private final EntityManagerFactory entityManagerFactory;

    private final DataSource dataSource;

    private final InvoiceItemRepository invoiceItemRepository;

    private final InvoiceRepository invoiceRepository;

    private final MemberService memberService;

    private final InvoiceService invoiceService;

    @Bean
    public Job memberBillingJob(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager) {
        return new JobBuilder(MEMBER_JOB_NAME, jobRepository)
                .start(memberTaskletStep(jobRepository, transactionManager))
                .build();
    }

    @Bean
    public Step memberTaskletStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
        return new StepBuilder(MEMBER_TASKLET_STEP, jobRepository).<Member, Invoice>chunk(10, transactionManager)
                .reader(getJpaPagingMemberItemReader())
                .processor(processor())
                .writer(writer())
                .build();
    }

    @Bean
    public JpaPagingItemReader<Member> getJpaPagingMemberItemReader() {
        return new JpaPagingItemReaderBuilder<Member>()
                .name("Member")
                .entityManagerFactory(entityManagerFactory)
                .queryString("select i from Member i")
                .pageSize(1000)
                .build();
    }

    @StepScope
    @Bean
    public ItemProcessor<Member, Invoice> processor() {
        final CompositeItemProcessor<Member, Invoice> processor = new CompositeItemProcessor<>();
        processor.setDelegates(Collections.singletonList(memberMembersBillingProcessor()));
        return processor;
    }

    @StepScope
    @Bean
    public MembersBillingProcessor memberMembersBillingProcessor() {
        return new MembersBillingProcessor(invoiceService);
    }

    @StepScope
    @Bean
    public ItemWriter<Invoice> writer() {
        return new BillingInvoiceWriter(invoiceRepository, invoiceItemRepository);
    }

    @Bean(name = "transactionManager")
    public PlatformTransactionManager getTransactionManager() {
        return new JpaTransactionManager();
    }

    @Bean(name = "jobRepository")
    public JobRepository getJobRepository() throws Exception {
        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDataSource(dataSource);
        factory.setTransactionManager(getTransactionManager());
        factory.afterPropertiesSet();
        return factory.getObject();
    }
}
