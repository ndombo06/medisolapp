package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateIndividualMemberRequest;
import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.request.UpdateStatusRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Individual;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.PreviousMembershipScheme;
import com.invenico.maas.members.repository.IndividualRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.EmployerService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.validators.PreviousSchemeValidator;
import java.util.ArrayList;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static com.invenico.maas.members.impl.WaitingPeriodService.applyConditionWaitingPeriod;
import static com.invenico.maas.members.impl.WaitingPeriodService.applyGeneralPeriod;
import static com.invenico.maas.members.impl.WaitingPeriodService.applyNoWaitingPeriodForOtherBenefits;
import static com.invenico.maas.members.impl.WaitingPeriodService.applyRemainingMonths;
import static com.invenico.maas.members.impl.WaitingPeriodService.checkIfMemberHasMoreThan24DaysInPreviousScheme;
import static com.invenico.maas.members.impl.WaitingPeriodService.checkIfMemberHasMoreThan90DaysAfterPreviousScheme;
import static com.invenico.maas.members.impl.WaitingPeriodService.applyMandatoryPeriod;
import static com.invenico.maas.members.impl.WaitingPeriodService.determineWaitingPeriod;
import static com.invenico.maas.members.impl.WaitingPeriodService.determineWaitingPeriodForLateRegistration;
import static com.invenico.maas.members.utils.MemberNumberGenerator.generateMemberNumber;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Service
@Transactional
public class MemberServiceImpl extends ReadBaseServiceImpl<Member> implements MemberService {

  private final MemberRepository memberRepository;

  private final PlanService planService;

  private final IndividualRepository individualRepository;

  private final EmployerService employerService;

  private final MemberWaitingPeriodRepository memberWaitingPeriodRepository;

  public MemberServiceImpl(MemberRepository memberRepository, PlanService planService,
      IndividualRepository individualRepository, EmployerService employerService,
      MemberWaitingPeriodRepository memberWaitingPeriodRepository) {
    super(memberRepository);
    this.memberRepository = memberRepository;
    this.planService = planService;
    this.individualRepository = individualRepository;
    this.employerService = employerService;
    this.memberWaitingPeriodRepository = memberWaitingPeriodRepository;
  }

  @Override
  public Member save(Member member) {
    return memberRepository.save(member);
  }

  @Override
  public Member createCorporateMember(CreateMemberRequest request) {

    validate(request);

    if (isNull(request.getEmployerId())) {
      throw new InvalidArgumentException("An employer should be provided");
    }

    val plan = planService.findById(request.getPlanId());
    val employer = employerService.findById(request.getEmployerId());
    val member = mapToEntity(request, Member.class);
    member.setPlan(plan);
    member.setEmployer(employer);
    member.setStatus(MemberStatus.ACTIVE);
    member.setJoinDate(LocalDate.now());
    val persistedMember = memberRepository.save(member);
    persistedMember.setMemberNumber(generateMemberNumber(persistedMember.getId(), "Member"));

    List<Benefit> benefits = planService.findAllBenefitByPlanId(plan.getId());

    List<MemberWaitingPeriod> memberWaitingPeriods;
    if (member.getJoinDate().isAfter(employer.getDateOfReceivingForms())) {
      memberWaitingPeriods = determineWaitingPeriodForLateRegistration(member, null, benefits);
    } else {
      memberWaitingPeriods = determineWaitingPeriod(member, null, benefits);
    }

    memberWaitingPeriodRepository.saveAll(memberWaitingPeriods);

    return memberRepository.save(persistedMember);
  }

  @Override
  public Member createIndividualMember(CreateIndividualMemberRequest request) {
    validate(request);
    PreviousSchemeValidator.validate(request.getPreviousMembershipSchemes());

    val plan = planService.findById(request.getPlanId());

    val member = mapToEntity(request, Member.class);

    member.setPlan(plan);
    member.setStatus(MemberStatus.ACTIVE);
    member.setJoinDate(LocalDate.now());
    val persistedMember = memberRepository.save(member);

    persistedMember.setMemberNumber(generateMemberNumber(persistedMember.getId(), "Member"));
    Individual individual = new Individual();

    individual = individualRepository.save(individual);
    persistedMember.setIndividual(individual);

    List<Benefit> benefits = planService.findAllBenefitByPlanId(plan.getId());

    List<MemberWaitingPeriod> memberWaitingPeriods = determineWaitingPeriod(member, null, benefits);

    memberWaitingPeriodRepository.saveAll(memberWaitingPeriods);

    return memberRepository.save(persistedMember);
  }

  @Override
  public Member updateMemberStatus(UpdateStatusRequest request) {
    validate(request);

    val member = findById(request.getMemberId());

    member.setStatus(request.getMemberStatus());
    return memberRepository.save(member);
  }

  @Override
  public Member updateMember(CreateMemberRequest request) {
    validate(request);
    PreviousSchemeValidator.validate(request.getPreviousMembershipSchemes());

    val member = findById(request.getId());

    if (nonNull(request.getEmployerId())) {
      val employer = employerService.findById(request.getEmployerId());
      member.setEmployer(employer);
    }
    val plan = planService.findById(request.getPlanId());
    member.setPlan(plan);

    updateEntity(member, request);

    return memberRepository.save(member);
  }

  @Override
  public Page<Member> findAllMembersByEmployerId(PageRequest pageRequest, long employerId,
      String searchQuery) {
    Specification<Member> memberSpec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("employer").get("id"),
            employerId);

    if (isNull(searchQuery)) {
      return this.memberRepository.findAll(memberSpec, pageRequest);
    } else {
      Specification<Member> spec = (new CustomSpecificationTemplateImplBuilder<Member>())
          .buildSpecification(searchQuery)
          .and(memberSpec);
      return this.repository.findAll(spec, pageRequest);
    }
  }

  @Override
  public Page<Member> findAllMembersByPlanId(PageRequest pageRequest, long planId,
      String searchQuery) {
    Specification<Member> memberSpec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("plan").get("id"), planId);

    if (isNull(searchQuery)) {
      return this.memberRepository.findAll(memberSpec, pageRequest);
    } else {
      Specification<Member> spec = (new CustomSpecificationTemplateImplBuilder<Member>())
          .buildSpecification(searchQuery)
          .and(memberSpec);
      return this.repository.findAll(spec, pageRequest);
    }
  }

  @Override
  public Member findMemberByMemberNumber(String memberNumber) {
    return memberRepository.findAllByMemberNumber(memberNumber);
  }

  @Override
  public List<Member> findAllMembersByEmployerId(Long id) {
    return memberRepository.findAllByEmployerId(id);
  }

  @Override
  public List<Member> findAllMembersByPlanId(Long planId) {
    return memberRepository.findAllByPlanId(planId);
  }

  @Override
  public void saveAll(List<Member> memberList) {
    memberRepository.saveAll(memberList);
  }

  @Override
  public Member findByIndividualId(Long individualId) {
    return memberRepository.findByIndividualId(individualId)
        .orElseThrow(() -> new RecordNotFoundException("Member record not found"));
  }

  @Override
  public List<MemberWaitingPeriodResponse> findBenefitsWaitingPeriods(Long memberId) {
    return memberWaitingPeriodRepository.findAllByMemberId(memberId)
        .stream()
        .map(MemberWaitingPeriodResponse::fromEntity)
        .toList();
  }
}
