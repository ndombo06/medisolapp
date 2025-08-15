package com.invenico.maas.billing.impl;

import com.invenico.maas.members.dto.response.AdminDashboardStatsDTO;
import com.invenico.maas.members.dto.response.ClinicDashboardStatsDTO;
import com.invenico.maas.members.dto.response.MemberDashboardStatsDTO;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.DashboardService;
import com.invenico.maas.members.repository.*;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final MemberRepository memberRepository;
    private final AgentRepository agentRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final VendorRepository vendorRepository;
    private final PaymentRepository paymentRepository;
    private final AuthenticatedUserUtil authenticatedUserUtil;
    private final ClinicVisitRepository clinicVisitRepository;

    @Transactional(readOnly = true)
    @Override
    @Cacheable(value = "adminDashboardStats")
    public AdminDashboardStatsDTO getAdminDashboardStats() {

        CompletableFuture<Long> members = CompletableFuture.supplyAsync(
                () -> timedQuery("Members count", memberRepository::countAll)
        );

        CompletableFuture<Long> agents = CompletableFuture.supplyAsync(
                () -> timedQuery("Agents count", agentRepository::countAll)
        );

        CompletableFuture<Long> clinics = CompletableFuture.supplyAsync(
                () -> timedQuery("Clinics count", serviceProviderRepository::countAll)
        );

        CompletableFuture<Long> vendors = CompletableFuture.supplyAsync(
                () -> timedQuery("Vendors count", vendorRepository::countAll)
        );

        CompletableFuture.allOf(members, agents, clinics, vendors).join();

        return new AdminDashboardStatsDTO(
                members.join(),
                agents.join(),
                clinics.join(),
                vendors.join()
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "clinicDashboardStats", key = "#providerId")
    public ClinicDashboardStatsDTO getClinicDashboardStats(Long providerId) {

        CompletableFuture<Long> totalMembersFuture =
                CompletableFuture.supplyAsync(() -> timedQuery("Total Members",
                        () -> memberRepository.countByProvider(providerId)));

        CompletableFuture<Long> activeMembersFuture =
                CompletableFuture.supplyAsync(() -> timedQuery("Active Members",
                        () -> memberRepository.countActiveByProvider(providerId)));

        CompletableFuture<BigDecimal> totalAmountFuture =
                CompletableFuture.supplyAsync(() -> timedQuery("Total Amount",
                        () -> paymentRepository.sumSuccessfulByProvider(providerId)));

        CompletableFuture<Long> totalVisitsFuture =
                CompletableFuture.supplyAsync(() -> timedQuery("Total Visits",
                        () -> clinicVisitRepository.countByProvider(providerId)));

        CompletableFuture.allOf(totalMembersFuture, activeMembersFuture, totalAmountFuture, totalVisitsFuture).join();

        return new ClinicDashboardStatsDTO(
                totalMembersFuture.join(),
                activeMembersFuture.join(),
                totalAmountFuture.join(),
                totalVisitsFuture.join()
        );
    }

    private <T> T timedQuery(String label, SupplierWithException<T> supplier) {
        long start = System.currentTimeMillis();
        log.info("Starting query: {}", label);
        try {
            T result = supplier.get();
            long end = System.currentTimeMillis();
            log.info("Completed query: {} | Duration: {} ms", label, (end - start));
            return result;
        } catch (Exception e) {
            log.error("Query failed: {}", label, e);
            throw new RuntimeException(e);
        }
    }

    @FunctionalInterface
    public interface SupplierWithException<T> {
        T get() throws Exception;
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDashboardStatsDTO getMemberDashboardStats() {

        final String memberNumber = authenticatedUserUtil.getUsername();

        final Long memberId = memberRepository.findMemberIdByMemberNumber(memberNumber);

        return memberRepository.getMemberDashboardStats(memberId);
    }
}
