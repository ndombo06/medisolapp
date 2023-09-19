package com.invenico.maas.members.impl;

import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateEmployerRequest;
import com.invenico.maas.members.dto.request.UpdateEmployerRequest;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.EmployerRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.service.EmployerService;
import com.invenico.maas.members.service.PlanService;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Service
@Transactional
public class EmployerServiceImpl extends ReadBaseServiceImpl<Employer>
        implements EmployerService {

    private final EmployerRepository employerRepository;

    private final PlanService planService;

    private final MemberRepository memberRepository;

    public EmployerServiceImpl(EmployerRepository employerRepository, PlanService planService,
                               MemberRepository memberRepository) {
        super(employerRepository);
        this.employerRepository = employerRepository;
        this.planService = planService;
        this.memberRepository = memberRepository;
    }

    @Override
    public Employer registerEmployer(CreateEmployerRequest request) {
        validate(request);

//        if (request.getMembers().size() < 10) {
//            throw new InvalidArgumentException("Corporate Groups or Pay-points must have a minimum of 10 Principal members");
//        }

        Employer employer = mapToEntity(request, Employer.class);

        val persistedEmployer = employerRepository.save(employer);

        val members = request.getMembers()
                .stream()
                .map(memberCreateRequest -> {

                    memberCreateRequest.setEmployerId(persistedEmployer.getId());
                    val member = mapToEntity(memberCreateRequest, Member.class);
                    val plan = planService.findById(memberCreateRequest.getPlanId());
                    member.setPlan(plan);

                    return member;
                }).collect(Collectors.toList());
        memberRepository.saveAll(members);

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
