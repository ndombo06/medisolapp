package com.invenico.maas.billing.batch;

import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.utils.BillingCycleUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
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
public class MemberBillingBatchConfig {

    private final EntityManagerFactory entityManagerFactory;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    @PersistenceContext
    private final EntityManager entityManager;
    private final MemberRepository memberRepository;

    private static final int CHUNK_SIZE = 500;
    private static final int READER_PAGE_SIZE = 500;

    @Bean
    public JpaPagingItemReader<Member> memberReader() {
        final String jpql = "SELECT m FROM Member m " +
                "JOIN FETCH m.plan p " +
                "WHERE m.status = 'ACTIVE' " +
                "  AND (m.nextBillingDate = :today OR m.nextBillingDate IS NULL) " +
                "ORDER BY m.id ASC";

        return new JpaPagingItemReaderBuilder<Member>()
                .name("memberPagingReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(jpql)
                .parameterValues(Map.of("today", LocalDate.now()))
                .pageSize(READER_PAGE_SIZE)
                .build();
    }

    @Bean
    public ItemProcessor<Member, BillingRequest> memberBillingProcessor() {
        return member -> {

            if (member.getId() % 1000 == 0) {
                log.info("Processed {} members so far", member.getId());
            }

            final LocalDate today = LocalDate.now();
            final BillingCycle cycle = member.getPlan().getBillingCycle();

            String billingPeriodKey = null;

            if (today.equals(member.getNextBillingDate())) {
                final InvoiceType invoiceType = (member.getRelationship() == Relationship.SELF)
                        ? InvoiceType.MEMBER_PRIMARY
                        : InvoiceType.MEMBER_DEPENDENT;

                billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

                final boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                        member.getId(), billingPeriodKey, invoiceType);

                if (!alreadyInvoiced) {
                    invoiceService.createMemberInvoice(member, invoiceType, billingPeriodKey);
                } else {
                    billingPeriodKey = null;
                }
            }

            if (member.getNextBillingDate() == null) {
                final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);
                member.setNextBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, cycle));
            }

            return new BillingRequest(member, billingPeriodKey);
        };
    }

    @Bean
    public ItemWriter<BillingRequest> memberBillingWriter() {
        return items -> {
            final LocalDate today = LocalDate.now();
            final List<Member> membersToSave = new ArrayList<>(items.size());

            for (BillingRequest req : items) {
                Member member = req.getMember();
                BillingCycle cycle = member.getPlan().getBillingCycle();

                if (member.getNextBillingDate() == null) {
                    LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);
                    member.setNextBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, cycle));
                }

                if (req.getBillingPeriodKey() != null) {
                    LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);
                    member.setRemainingVisits(0);
                    member.setLastResetDate(cycleStart);
                    member.setNextBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, cycle));

                    log.debug("Invoice created for member [{}], period [{}]",
                            member.getMemberNumber(), req.getBillingPeriodKey());
                }

                membersToSave.add(member);
            }

            if (!membersToSave.isEmpty()) {
                log.info("saving members to database");
                memberRepository.saveAllAndFlush(membersToSave);
                entityManager.clear();
                log.info("Saved and flushed {} members", membersToSave.size());
            }
        };
    }

    @Bean
    public Step memberBillingStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
        return new StepBuilder("memberBillingStep", jobRepository)
                .<Member, BillingRequest>chunk(CHUNK_SIZE, transactionManager)
                .reader(memberReader())
                .processor(memberBillingProcessor())
                .writer(memberBillingWriter())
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