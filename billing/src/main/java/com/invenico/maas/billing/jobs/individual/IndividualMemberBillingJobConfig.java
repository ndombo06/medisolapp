package com.invenico.maas.billing.jobs.individual;

import com.invenico.maas.billing.jobs.BillingInvoiceWriter;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Individual;
import com.invenico.maas.members.service.MemberService;
import jakarta.persistence.EntityManagerFactory;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Collections;

@Slf4j
@Configuration
public class IndividualMemberBillingJobConfig {

    public static final String INDIVIDUAL_TASKLET_STEP = "individualTaskletStep";

    private static final String INDIVIDUAL_JOB_NAME = "individualBillingJob";

    private final EntityManagerFactory entityManagerFactory;

    private final DataSource dataSource;

    private final InvoiceItemRepository invoiceItemRepository;

    private final InvoiceRepository invoiceRepository;

    private final MemberService memberService;

    private final InvoiceService invoiceService;

    @Autowired
    public IndividualMemberBillingJobConfig(EntityManagerFactory entityManagerFactory, DataSource dataSource,
                                            InvoiceItemRepository invoiceItemRepository, InvoiceRepository invoiceRepository,
                                            MemberService memberService, InvoiceService invoiceService) {
        this.entityManagerFactory = entityManagerFactory;
        this.dataSource = dataSource;
        this.invoiceItemRepository = invoiceItemRepository;
        this.invoiceRepository = invoiceRepository;
        this.memberService = memberService;
        this.invoiceService = invoiceService;
    }

    @Bean
    public Job individualBillingJob(JobRepository jobRepository,
                                    PlatformTransactionManager transactionManager) {
        return new JobBuilder(INDIVIDUAL_JOB_NAME, jobRepository)
                .start(individualTaskletStep(jobRepository, transactionManager))
                .build();
    }

    @Bean
    public Step individualTaskletStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager) {
        return new StepBuilder(INDIVIDUAL_TASKLET_STEP, jobRepository).<Individual, Invoice>chunk(10, transactionManager)
                .reader(getJpaPagingIndividualItemReader())
                .processor(processor())
                .writer(writer())
                .build();
    }

    @Bean
    public JpaPagingItemReader<Individual> getJpaPagingIndividualItemReader() {
        return new JpaPagingItemReaderBuilder<Individual>()
                .name("Individual")
                .entityManagerFactory(entityManagerFactory)
                .queryString("select i from Individual i")
                .pageSize(1000)
                .build();
    }

    @StepScope
    @Bean
    public ItemProcessor<Individual, Invoice> processor() {
        final CompositeItemProcessor<Individual, Invoice> processor = new CompositeItemProcessor<>();
        processor.setDelegates(Collections.singletonList(individualMembersBillingProcessor()));
        return processor;
    }

    @StepScope
    @Bean
    public IndividualMembersBillingProcessor individualMembersBillingProcessor() {
        return new IndividualMembersBillingProcessor(memberService, invoiceService);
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
