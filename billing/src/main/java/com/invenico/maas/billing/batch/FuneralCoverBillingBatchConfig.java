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

import static com.invenico.maas.members.enums.MemberStatus.ACTIVE;
import static com.invenico.maas.members.enums.MemberStatus.WAITING_PERIOD;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class FuneralCoverBillingBatchConfig {

    private final EntityManagerFactory entityManagerFactory;
    private final MemberRepository memberRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    private static final int CHUNK_SIZE = 500;
    private static final int READER_PAGE_SIZE = 500;
    private static final BillingCycle BILLING_CYCLE = BillingCycle.MONTHLY;

    @Bean
    public JpaPagingItemReader<Member> funeralCoverReader() {
        String jpql = "SELECT m FROM Member m " +
                "WHERE m.cashFuneralCover.funeralCoverStatus IN (:statues) " +
                "AND (m.nextFuneralCoverBillingDate = :today OR m.nextFuneralCoverBillingDate IS NULL) " +
                "ORDER BY m.id ASC";

        return new JpaPagingItemReaderBuilder<Member>()
                .name("funeralCoverPagingReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(jpql)
                .parameterValues(Map.of("today", LocalDate.now(), "statues", List.of(WAITING_PERIOD, ACTIVE)))
                .pageSize(READER_PAGE_SIZE)
                .build();
    }

    @Bean
    public ItemProcessor<Member, BillingRequest> funeralCoverProcessor() {
        return member -> {

            if (member.getId() % 1000 == 0) {
                log.info("Processed {} funeral cover members so far", member.getId());
            }

            LocalDate today = LocalDate.now();
            LocalDate nextBilling = member.getNextFuneralCoverBillingDate() != null
                    ? member.getNextFuneralCoverBillingDate()
                    : null;

            String billingPeriodKey = null;

            if (nextBilling == null) {
                LocalDate cycleStart = BillingCycleUtil.cycleStart(today, BILLING_CYCLE);
                member.setNextFuneralCoverBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                nextBilling = member.getNextFuneralCoverBillingDate();
            }

            if (today.equals(nextBilling)) {
                billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(BILLING_CYCLE, today);

                boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                        member.getId(), billingPeriodKey, InvoiceType.CASH_FUNERAL_COVER);

                if (!alreadyInvoiced) {
                    invoiceService.createCashFuneralInvoice(member, BILLING_CYCLE);
                } else {
                    billingPeriodKey = null;
                }
            }

            return new BillingRequest(member, billingPeriodKey);
        };
    }

    @Bean
    public ItemWriter<BillingRequest> funeralCoverWriter() {
        return items -> {
            LocalDate today = LocalDate.now();
            List<Member> updatedMembers = new ArrayList<>();

            for (BillingRequest req : items) {
                Member member = req.getMember();

                if (member.getNextFuneralCoverBillingDate() == null) {
                    LocalDate cycleStart = BillingCycleUtil.cycleStart(today, BILLING_CYCLE);
                    member.setNextFuneralCoverBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                }

                if (req.getBillingPeriodKey() != null) {
                    LocalDate cycleStart = BillingCycleUtil.cycleStart(today, BILLING_CYCLE);
                    member.setNextFuneralCoverBillingDate(BillingCycleUtil.nextCycleStart(cycleStart, BILLING_CYCLE));
                    log.debug("Invoice created for funeral cover member [{}], period [{}]",
                            member.getId(), req.getBillingPeriodKey());
                }

                updatedMembers.add(member);
            }

            memberRepository.saveAll(updatedMembers);
            memberRepository.flush();
        };
    }

    @Bean
    public Step funeralCoverBillingStep(JobRepository jobRepository,
                                        PlatformTransactionManager transactionManager) {
        return new StepBuilder("funeralCoverBillingStep", jobRepository)
                .<Member, BillingRequest>chunk(CHUNK_SIZE, transactionManager)
                .reader(funeralCoverReader())
                .processor(funeralCoverProcessor())
                .writer(funeralCoverWriter())
                .build();
    }

    @Bean
    public Job funeralCoverBillingJob(JobRepository jobRepository,
                                      Step funeralCoverBillingStep) {
        return new JobBuilder("funeralCoverBillingJob", jobRepository)
                .start(funeralCoverBillingStep)
                .build();
    }
}
