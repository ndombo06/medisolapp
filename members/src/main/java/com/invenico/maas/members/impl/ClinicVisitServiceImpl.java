package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.dto.request.ClinicVisitRequest;
import com.invenico.maas.members.dto.response.ClinicVisitResponse;
import com.invenico.maas.members.mappers.ClinicVisitMapper;
import com.invenico.maas.members.model.ClinicVisit;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.ServiceOffered;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.ClinicVisitRepository;
import com.invenico.maas.members.service.ClinicVisitService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class ClinicVisitServiceImpl implements ClinicVisitService {

    private final ClinicVisitRepository clinicVisitRepository;

    private final MemberService memberService;

    private final ServiceProviderService serviceProviderService;

    private final ClinicVisitMapper clinicVisitMapper;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final UserService userService;

    @Override
    public ClinicVisitResponse createVisit(final ClinicVisitRequest request) {
        validate(request);

        final Member member = memberService.findById(request.getMemberId());

        final ServiceProvider serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        // deduct a credit
        if (member.getRemainingVisits() > 0) {
            member.setRemainingVisits(member.getRemainingVisits() - 1);
        } else {
            throw new InvalidRequestException(
                    "No visits remaining. Please pay membership subscription.");
        }

        final LocalDate today = LocalDate.now();
        final LocalDate start = BillingCycleUtil.cycleStart(today, member.getPlan().getBillingCycle());
        final LocalDate next = BillingCycleUtil.nextCycleStart(start, member.getPlan().getBillingCycle());

        final long count = clinicVisitRepository.countByMemberAndVisitDateTimeBetween(
                member,
                start.atStartOfDay(),
                next.atStartOfDay()
        );

        final ClinicVisit visit = new ClinicVisit();
        visit.setVisitDate(request.getVisitDate().atTime(LocalTime.now()));
        visit.setId(UUID.randomUUID().toString());
        visit.setVisitNumber((int) count + 1);

        visit.setMember(member);
        visit.setServiceProvider(serviceProvider);
        visit.setCurrencyCode(request.getCurrencyCode());

        final List<ServiceOffered> services = request.getServices().stream().map(s -> {
            final ServiceOffered service = new ServiceOffered();
            service.setServiceName(s.getServiceName());
            service.setDescription(s.getDescription());
            service.setCost(s.getCost());
            return service;
        }).collect(Collectors.toList());

        visit.setServices(services);
        final BigDecimal totalCost = services.stream()
                .map(ServiceOffered::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        visit.setTotalCost(totalCost);

        final ClinicVisit savedVisit = clinicVisitRepository.save(visit);
        return clinicVisitMapper.toResponse(savedVisit);
    }

    @Override
    public Page<ClinicVisitResponse> findVisitsByMemberId(final Long memberId, final PageRequest pageRequest) {
        return clinicVisitRepository.findByMemberId(memberId, pageRequest)
                .map(clinicVisitMapper::toResponse);
    }

    @Override
    public ClinicVisitResponse findVisitById(final String visitId) {
        final ClinicVisit visit = clinicVisitRepository.findById(visitId)
                .orElseThrow(() -> new RecordNotFoundException("Visit not found"));
        return clinicVisitMapper.toResponse(visit);
    }

    @Override
    public Page<ClinicVisitResponse> findMemberProfileVisits(int page, int size) {

        final PageRequest pageRequest = PageRequest.of(page, size);
        final String memberNumber = authenticatedUserUtil.getUsername();

        return clinicVisitRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(clinicVisitMapper::toResponse);
    }

    @Override
    public Page<ClinicVisitResponse> findServiceProviderProfileVisits(int page, int size, String memberNumber) {
        final String username = authenticatedUserUtil.getUsername();
        final User user = userService.findByUsername(username);

        if (nonNull(memberNumber)) {
            return clinicVisitRepository.findAllByServiceProviderIdAndMemberMemberNumber(user.getServiceProviderId(),
                    memberNumber, PageRequest.of(page, size)).map(clinicVisitMapper::toResponse);
        }

        return clinicVisitRepository.findAllByServiceProviderId(user.getServiceProviderId(),
                PageRequest.of(page, size)).map(clinicVisitMapper::toResponse);
    }

    @Override
    public Page<ClinicVisitResponse> findAllVisits(String memberNumber, PageRequest pageRequest) {
        if (nonNull(memberNumber)) {
            return clinicVisitRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                    .map(clinicVisitMapper::toResponse);
        }
        return clinicVisitRepository.findAll(pageRequest).map(clinicVisitMapper::toResponse);
    }
}