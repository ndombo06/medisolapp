package com.invenico.maas.billing.schedulers;

import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final MemberRepository memberRepository;
    private final InvoiceService invoiceService;

    @Transactional(readOnly = true)
    public void processActiveMembers(LocalDate today) {
        try (Stream<Member> stream = memberRepository.streamAllActiveMembers()) {
            stream.forEach(member -> {
                try {
                    invoiceService.updateMemberBilling(member, today);
                } catch (Exception e) {
                    log.error("Failed to process member [{}]: {}", member.getId(), e.getMessage(), e);
                }
            });
        }
    }

    @Transactional(readOnly = true)
    public void processActiveSmes(LocalDate today) {
        try (Stream<Member> stream = memberRepository.streamAllActiveSmes()) {
            stream.forEach(member -> {
                try {
                    invoiceService.updateSmeBilling(member, today);
                } catch (Exception e) {
                    log.error("Failed to process SME [{}]: {}", member.getId(), e.getMessage(), e);
                }
            });
        }
    }

    @Transactional(readOnly = true)
    public void processFuneralCoverMembers(LocalDate today) {
        try (Stream<Member> stream = memberRepository.streamEnrolledFuneralCoverMembers()) {
            stream.forEach(member -> {
                try {
                    invoiceService.updateFuneralCoverBilling(member, today);
                } catch (Exception e) {
                    log.error("Failed to process funeral cover [{}]: {}", member.getId(), e.getMessage(), e);
                }
            });
        }
    }
}
