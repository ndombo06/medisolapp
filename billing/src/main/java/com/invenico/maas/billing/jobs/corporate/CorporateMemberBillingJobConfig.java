package com.invenico.maas.billing.jobs.corporate;

import com.invenico.maas.billing.jobs.BillingInvoiceWriter;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Employer;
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
public class CorporateMemberBillingJobConfig {

    public static final String CORPORATE_TASKLET_STEP = "corporateTaskletStep";

    private static final String CORPORATE_JOB_NAME = "corporateMemberBillingJob";

    private final EntityManagerFactory entityManagerFactory;

    private final DataSource dataSource;

    private final InvoiceItemRepository invoiceItemRepository;

    private final InvoiceRepository invoiceRepository;

    private final MemberService memberService;

    private final InvoiceService invoiceService;

    @Autowired
    public CorporateMemberBillingJobConfig(EntityManagerFactory entityManagerFactory, DataSource dataSource,
                                           InvoiceItemRepository invoiceItemRepository, InvoiceRepository invoiceRepository,
                                           MemberService memberService, InvoiceService invoiceService) {
        this.entityManagerFactory = entityManagerFactory;
        this.dataSource = dataSource;
        this.invoiceItemRepository = invoiceItemRepository;
        this.invoiceRepository = invoiceRepository;
        this.memberService = memberService;
        this.invoiceService = invoiceService;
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

    @Bean
    public Job corporateMemberBillingJob(JobRepository jobRepository,
                                         PlatformTransactionManager transactionManager) {
        return new JobBuilder(CORPORATE_JOB_NAME, jobRepository)
                .start(corporateMemberTaskletStep(jobRepository, transactionManager))
                .build();
    }

    @Bean
    public Step corporateMemberTaskletStep(JobRepository jobRepository,
                                           PlatformTransactionManager transactionManager) {
        return new StepBuilder(CORPORATE_TASKLET_STEP, jobRepository).<Employer, Invoice>chunk(10, transactionManager)
                .reader(getJpaPagingEmployerItemReader())
                .processor(employerProcessor())
                .writer(writer())
                .build();
    }

    @Bean
    public JpaPagingItemReader<Employer> getJpaPagingEmployerItemReader() {
        return new JpaPagingItemReaderBuilder<Employer>()
                .name("Employer")
                .entityManagerFactory(entityManagerFactory)
                .queryString("select e from Employer e")
                .pageSize(10)
                .build();
    }

    @StepScope
    @Bean
    public ItemProcessor<Employer, Invoice> employerProcessor() {
        final CompositeItemProcessor<Employer, Invoice> processor = new CompositeItemProcessor<>();
        processor.setDelegates(Collections.singletonList(corporateMembersBillingProcessor()));
        return processor;
    }

    @StepScope
    @Bean
    public CorporateMembersBillingProcessor corporateMembersBillingProcessor() {
        return new CorporateMembersBillingProcessor(memberService, invoiceService);
    }


}
