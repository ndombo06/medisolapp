package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static com.invenico.maas.members.helpers.WaitingPeriodService.determineWaitingPeriod;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateEmployerRequest;
import com.invenico.maas.members.dto.request.UpdateEmployerRequest;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.repository.EmployerRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.EmployerService;
import com.invenico.maas.members.service.PlanService;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployerServiceImpl extends ReadBaseServiceImpl<Employer>
        implements EmployerService {

    private final EmployerRepository employerRepository;

    private final PlanService planService;

    private final MemberRepository memberRepository;

    private final MemberWaitingPeriodRepository memberWaitingPeriodRepository;

    public EmployerServiceImpl(EmployerRepository employerRepository, PlanService planService,
                               MemberRepository memberRepository,
        MemberWaitingPeriodRepository memberWaitingPeriodRepository) {
        super(employerRepository);
        this.employerRepository = employerRepository;
        this.planService = planService;
        this.memberRepository = memberRepository;
        this.memberWaitingPeriodRepository = memberWaitingPeriodRepository;
    }

    @Override
    public Employer registerEmployer(CreateEmployerRequest request) {
        validate(request);

        if (request.getMembers().size() < 10) {
            throw new InvalidArgumentException("Corporate Groups or Pay-points must have a minimum of 10 Principal members");
        }

        Employer employer = mapToEntity(request, Employer.class);

        val persistedEmployer = employerRepository.save(employer);

        val members = request.getMembers()
                .stream()
                .map(memberCreateRequest -> {

                    memberCreateRequest.setEmployerId(persistedEmployer.getId());
                    val member = mapToEntity(memberCreateRequest, Member.class);
                    member.setStatus(MemberStatus.ACTIVE);
                    member.setJoinDate(LocalDate.now());
                    val plan = planService.findById(memberCreateRequest.getPlanId());
                    member.setPlan(plan);

                    return member;
                }).collect(Collectors.toList());

        val persistedMembers= memberRepository.saveAll(members);

        List<MemberWaitingPeriod> memberWaitingPeriods = persistedMembers.stream()
            .flatMap(member -> {

              List<Benefit> benefits = planService.findAllBenefitByPlanId(member.getPlan().getId());

              return determineWaitingPeriod(member, null, benefits).stream();

            }).toList();

        memberWaitingPeriodRepository.saveAll(memberWaitingPeriods);

        return persistedEmployer;
    }

    @Override
    public Employer updateEmployer(UpdateEmployerRequest request) {
        validate(request);

        val employer = findById(request.getEmployerId());

        updateEntity(employer, request);

        return employerRepository.save(employer);
    }

    @Override
    public void save(Employer employer) {
        employerRepository.save(employer);
    }
}
