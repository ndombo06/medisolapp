package com.invenico.maas.billing.batch;

import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.utils.BillingCycleUtil;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SmeBillingBatchConfig {

    private final EntityManagerFactory entityManagerFactory;
    private final MemberRepository memberRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    private static final int CHUNK_SIZE = 500;
    private static final int READER_PAGE_SIZE = 500;
    private static final BillingCycle BILLING_CYCLE = BillingCycle.MONTHLY;

    @Bean
    public JpaPagingItemReader<Member> smeReader() {
        String jpql = "SELECT m FROM Member m JOIN SmeMember v ON v.member = m " +
                "WHERE v.vendorStatus = 'ACTIVE'" +
                "  AND (m.nextSmeBillingDate = :today OR m.nextSmeBillingDate IS NULL)" +
                "ORDER BY m.id ASC";

        return new JpaPagingItemReaderBuilder<Member>()
                .name("smePagingReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(jpql)
                .parameterValues(Map.of("today", LocalDate.now()))
                .pageSize(READER_PAGE_SIZE)
                .build();
    }

    @Bean
    public ItemProcessor<Member, BillingRequest> smeBillingProcessor() {
        return member -> {

            log.info("Creating sme billing request for member id {}", member.getId());
            if (member.getId() % 1000 == 0) {
                log.info("Processed {} sme members so far", member.getId());
            }

            LocalDate today = LocalDate.now();
            LocalDate nextBilling = member.getNextSmeBillingDate() != null
                    ? member.getNextSmeBillingDate()
                    : null;

            String billingPeriodKey = null;

            if (nextBilling == null) {
                LocalDate cycleStart = BillingCycleUtil.cycleStart(today, BILLING_CYCLE);
                member.setNextSmeBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                nextBilling = member.getNextSmeBillingDate();
            }

            if (today.equals(nextBilling)) {
                billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(BILLING_CYCLE, today);

                boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                        member.getId(), billingPeriodKey, InvoiceType.SME_SUBSCRIPTION);

                if (!alreadyInvoiced) {
                    invoiceService.createSmeInvoice(member, BILLING_CYCLE);
                } else {
                    billingPeriodKey = null;
                }
            }

            return new BillingRequest(member, billingPeriodKey);
        };
    }

    @Bean
    public ItemWriter<BillingRequest> smeBillingWriter() {
        return items -> {
            LocalDate today = LocalDate.now();
            List<Member> updatedMembers = new ArrayList<>();
            LocalDate cycleStart = BillingCycleUtil.cycleStart(today, BILLING_CYCLE);
            for (BillingRequest req : items) {
                Member member = req.getMember();

                if (member.getNextSmeBillingDate() == null) {
                    member.setNextSmeBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                }

                if (req.getBillingPeriodKey() != null) {
                    member.setNextSmeBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                    log.debug("SME invoice created for member [{}], period [{}]",
                            member.getId(), req.getBillingPeriodKey());
                }

                updatedMembers.add(member);
            }

            memberRepository.saveAll(updatedMembers);
            memberRepository.flush();
        };
    }

    @Bean
    public Step smeBillingStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager) {
        return new StepBuilder("smeBillingStep", jobRepository)
                .<Member, BillingRequest>chunk(CHUNK_SIZE, transactionManager)
                .reader(smeReader())
                .processor(smeBillingProcessor())
                .writer(smeBillingWriter())
                .build();
    }

    @Bean
    public Job smeBillingJob(JobRepository jobRepository,
                             Step smeBillingStep) {
        return new JobBuilder("smeBillingJob", jobRepository)
                .start(smeBillingStep)
                .build();
    }
}
