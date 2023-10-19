package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static com.invenico.maas.members.enums.Relationship.CHILD;
import static com.invenico.maas.members.enums.Relationship.SPOUSE;
import static com.invenico.maas.members.helpers.WaitingPeriodService.determineWaitingPeriod;
import static com.invenico.maas.members.helpers.WaitingPeriodService.determineWaitingPeriodForLateRegistration;
import static com.invenico.maas.members.utils.MemberNumberGenerator.generateMemberNumber;
import static java.util.Objects.isNull;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateDependentRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.repository.DependentRepository;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.validators.PreviousSchemeValidator;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Objects;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class DependentServiceImpl extends ReadBaseServiceImpl<Dependent> implements DependentService {

    private final DependentRepository dependentRepository;

    private final MemberService memberService;

    private final PlanService planService;

    private final MemberWaitingPeriodRepository memberWaitingPeriodRepository;

    public DependentServiceImpl(DependentRepository dependentRepository,
                                MemberService memberService, PlanService planService,
                                MemberWaitingPeriodRepository memberWaitingPeriodRepository) {
        super(dependentRepository);
        this.dependentRepository = dependentRepository;
        this.memberService = memberService;
        this.planService = planService;
        this.memberWaitingPeriodRepository = memberWaitingPeriodRepository;
    }

    @Override
    public Dependent createDependent(CreateDependentRequest request) {
        validate(request);
        PreviousSchemeValidator.validate(request.getPreviousMembershipSchemes());

        val member = memberService.findById(request.getMemberId());

        validateDependent(request, member);

        val plan = planService.findById(request.getPlanId());

        val dependent = mapToEntity(request, Dependent.class);

        dependent.setMember(member);
        dependent.setPlan(plan);

        val persistedDependent = dependentRepository.save(dependent);
        persistedDependent.setMemberNumber(generateMemberNumber(persistedDependent.getId(), "Dependent"));

        List<Benefit> benefits = planService.findAllBenefitByPlanId(plan.getId());

        List<MemberWaitingPeriod> memberWaitingPeriods;
        if (member.getJoinDate().isAfter(member.getJoinDate())) {
            memberWaitingPeriods = determineWaitingPeriodForLateRegistration(null, persistedDependent, benefits);
        } else {
            memberWaitingPeriods = determineWaitingPeriod(null, persistedDependent, benefits);
        }

        memberWaitingPeriodRepository.saveAll(memberWaitingPeriods);

        return dependentRepository.save(persistedDependent);
    }

    @Override
    public Dependent updateDependent(CreateDependentRequest request) {
        validate(request);
        PreviousSchemeValidator.validate(request.getPreviousMembershipSchemes());

        val dependent = findById(request.getId());
        val member = memberService.findById(request.getMemberId());
        validateDependent(request, member);
        val plan = planService.findById(request.getPlanId());

        updateEntity(dependent, request);
        dependent.setMember(member);
        dependent.setPlan(plan);
        return dependentRepository.save(dependent);
    }

    @Override
    public Page<Dependent> findAllDependentsByMemberId(PageRequest pageRequest,
                                                       long memberId, String searchQuery) {

        Specification<Dependent> memberSpec =
                (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("member").get("id"), memberId);

        if (isNull(searchQuery)) {
            return this.dependentRepository.findAll(memberSpec, pageRequest);
        } else {
            Specification<Dependent> spec = (new CustomSpecificationTemplateImplBuilder<Dependent>())
                    .buildSpecification(searchQuery)
                    .and(memberSpec);
            return this.repository.findAll(spec, pageRequest);
        }
    }

    @Override
    public Dependent findDependentByMemberNumber(String memberNumber) {
        return dependentRepository.findByMemberNumber(memberNumber)
            .orElseThrow(()-> new RecordNotFoundException("Dependent with member number : " + memberNumber + " not found"));
    }

    @Override
    public void save(Dependent dependent) {
        dependentRepository.save(dependent);
    }

    @Override
    public List<Dependent> findAllDependentsByMemberId(Long memberId) {
        return dependentRepository.findAllByMemberId(memberId);
    }

    @Override
    public void saveAll(List<Dependent> dependentList) {
        dependentRepository.saveAll(dependentList);
    }

    @Override
    public List<Dependent> findAllDependentsByPlanId(Long planId) {
        return dependentRepository.findAllByPlanId(planId);
    }

    @Override
    public List<MemberWaitingPeriodResponse> findBenefitsWaitingPeriods(Long dependentId) {
        return memberWaitingPeriodRepository.findAllByDependentId(dependentId)
                .stream()
                .map(MemberWaitingPeriodResponse::fromEntity)
                .toList();
    }

    private void validateDependent(CreateDependentRequest request, Member member) {
        if (SPOUSE == request.getRelationship() || CHILD == request.getRelationship()) {
            if (!Objects.equals(member.getPlan().getId(), request.getPlanId())) {
                throw new InvalidRequestException("The principal member's spouse or children must also be registered on the same plan.");
            }
        }

        if (SPOUSE == request.getRelationship()) {
            val age = Period.between(request.getDateOfBirth(), LocalDate.now()).getYears();
            if (age < 18) {
                throw new InvalidRequestException("Relationship “Spouse” cannot be selected for someone under the age of 18");
            }
        }
    }
}
