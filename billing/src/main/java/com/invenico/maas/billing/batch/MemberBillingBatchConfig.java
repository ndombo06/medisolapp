package com.invenico.maas.billing.batch;

import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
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

@Configuration
@RequiredArgsConstructor
@Slf4j
public class MemberBillingBatchConfig {

    private final EntityManagerFactory entityManagerFactory;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final MemberService memberService;

    private static final int CHUNK_SIZE = 100;
    private static final int READER_PAGE_SIZE = 100;

    @Bean
    public JpaPagingItemReader<Member> memberReader() {
        String jpql = "SELECT m FROM Member m WHERE m.status = 'ACTIVE' ORDER BY m.id";
        return new JpaPagingItemReaderBuilder<Member>()
                .name("memberPagingReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(jpql)
                .pageSize(READER_PAGE_SIZE)
                .build();
    }

    @Bean
    public ItemProcessor<Member, MemberBillingRequest> memberBillingProcessor() {
        return member -> {
            log.info("Creating member billing request for member id {}", member.getId());
            LocalDate today = LocalDate.now();
            BillingCycle cycle = member.getPlan().getBillingCycle();
            LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);

            if (!today.equals(cycleStart)) {
                return null; // skip, not billable today
            }

            InvoiceType invoiceType =
                    (member.getRelationship() == Relationship.SELF)
                            ? InvoiceType.MEMBER_PRIMARY
                            : InvoiceType.MEMBER_DEPENDENT;

            String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

            boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                    member.getId(), billingPeriodKey, invoiceType);

            if (alreadyInvoiced) {
                log.info("Skipping member [{}] - invoice already exists for [{}]",
                        member.getId(), billingPeriodKey);
                return null;
            }

            invoiceService.createMemberInvoice(member, invoiceType, billingPeriodKey);

            return new MemberBillingRequest(member, invoiceType, billingPeriodKey);
        };
    }

    @Bean
    public ItemWriter<MemberBillingRequest> memberBillingWriter() {
        return items -> {
            for (MemberBillingRequest req : items) {
                Member member = req.getMember();
                try {

                    BillingCycle cycle = member.getPlan().getBillingCycle();
                    LocalDate cycleStart = BillingCycleUtil.cycleStart(LocalDate.now(), cycle);

                    member.setRemainingVisits(0);
                    member.setLastResetDate(cycleStart);
                    LocalDate next = BillingCycleUtil.nextCycleStart(cycleStart, cycle);
                    member.setNextBillingDate(next);

                    memberService.save(member);

                    log.info("Invoice created for member [{}], period [{}]",
                            member.getId(), req.getBillingPeriodKey());
                } catch (Exception e) {
                    log.error("Failed to process member [{}]: {}", member.getId(), e.getMessage(), e);
                    throw e; // let batch retry/skip handle it
                }
            }
        };
    }

    @Bean
    public Step memberBillingStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
        return new StepBuilder("memberBillingStep", jobRepository)
                .<Member, MemberBillingRequest>chunk(CHUNK_SIZE, transactionManager)
                .reader(memberReader())
                .processor(memberBillingProcessor())
                .writer(memberBillingWriter())
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(1000)
                .build();
    }

    @Bean
    public Job memberBillingJob(JobRepository jobRepository,
                                Step memberBillingStep) {
        return new JobBuilder("memberBillingJob", jobRepository)
                .start(memberBillingStep)
                .build();
    }
}
