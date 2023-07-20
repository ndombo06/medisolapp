package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.isNull;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.ChangeCorporateGroupPlanRequest;
import com.invenico.maas.members.dto.request.ChangeDependentPlanRequest;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.PlanHistory;
import com.invenico.maas.members.repository.PlanHistoryRepository;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.EmployerService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanHistoryService;
import com.invenico.maas.members.service.PlanService;
import java.time.LocalDate;
import java.util.List;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlanHistoryServiceImpl extends ReadBaseServiceImpl<PlanHistory> implements
    PlanHistoryService {

  private final PlanHistoryRepository planHistoryRepository;

  private final MemberService memberService;

  private final PlanService planService;

  private final DependentService dependentService;

  private final EmployerService employerService;

  public PlanHistoryServiceImpl(PlanHistoryRepository planHistoryRepository,
      MemberService memberService, PlanService planService, DependentService dependentService,
      EmployerService employerService) {
    super(planHistoryRepository);
    this.planHistoryRepository = planHistoryRepository;
    this.memberService = memberService;
    this.planService = planService;
    this.dependentService = dependentService;
    this.employerService = employerService;
  }

  @Override
  public Page<PlanHistory> findAllByMemberId(Long memberId, PageRequest pageRequest,
      String searchQuery) {
    Specification<PlanHistory> memberSpec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("member").get("id"),
            memberId);

    if (isNull(searchQuery)) {
      return this.planHistoryRepository.findAll(memberSpec, pageRequest);
    } else {
      Specification<PlanHistory> spec = (new CustomSpecificationTemplateImplBuilder<PlanHistory>())
          .buildSpecification(searchQuery)
          .and(memberSpec);
      return this.planHistoryRepository.findAll(spec, pageRequest);
    }
  }

  @Override
  public Page<PlanHistory> findAllByDependentId(Long dependentId, PageRequest pageRequest,
      String searchQuery) {
    Specification<PlanHistory> dependentSpec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("dependent").get("id"),
            dependentId);

    if (isNull(searchQuery)) {
      return this.planHistoryRepository.findAll(dependentSpec, pageRequest);
    } else {
      Specification<PlanHistory> spec = (new CustomSpecificationTemplateImplBuilder<PlanHistory>())
          .buildSpecification(searchQuery)
          .and(dependentSpec);
      return this.planHistoryRepository.findAll(spec, pageRequest);
    }
  }

  @Override
  public PlanHistory changeMemberPlan(ChangePrincipalMemberPlanRequest request) {
    validate(request);

    if (request.getOldPlanId().equals(request.getNewPlanId())) {
      throw new InvalidRequestException("New plan should not be the same with old plan");
    }

    val member = memberService.findMemberByMemberNumber(request.getMemberNumber());

    val oldPlan = planService.findById(request.getOldPlanId());

    val newPlan = planService.findById(request.getNewPlanId());

    val planHistory = PlanHistory.of(oldPlan, member, null, request.getStartDate(), newPlan,
        request.getStartDate());

    if (LocalDate.now().isEqual(request.getStartDate())) {
      member.setPlan(newPlan);
      memberService.save(member);
    }

    if (request.isChangeWholeFamily()) {

      List<Dependent> dependents = dependentService.findAllDependentsByMemberId(member.getId());

      val planHistories = dependents.stream()
          .map(dependent -> {

            val dependentPlanHistory = PlanHistory.of(oldPlan, null, dependent,
                request.getStartDate(), newPlan, request.getStartDate());

            if (LocalDate.now().isEqual(request.getStartDate())) {
              dependent.setPlan(newPlan);
              dependentService.save(dependent);
            }

            return dependentPlanHistory;
          }).toList();
      planHistoryRepository.saveAll(planHistories);
    }

    return planHistoryRepository.save(planHistory);
  }

  @Override
  public PlanHistory changeDependentPlan(ChangeDependentPlanRequest request) {
    validate(request);
    if (request.getOldPlanId().equals(request.getNewPlanId())) {
      throw new InvalidRequestException("New plan should not be the same with old plan");
    }

    val dependent = dependentService.findDependentByMemberNumber(request.getMemberNumber());

    val oldPlan = planService.findById(request.getOldPlanId());

    val newPlan = planService.findById(request.getNewPlanId());

    val planHistory = PlanHistory.of(oldPlan, null, dependent, request.getStartDate(), newPlan,
        request.getStartDate());

    if (LocalDate.now().isEqual(request.getStartDate())) {
      dependent.setPlan(newPlan);
      dependentService.save(dependent);
    }

    return planHistoryRepository.save(planHistory);
  }

  @Override
  public void changeCorporateGroupPlan(ChangeCorporateGroupPlanRequest request) {
    validate(request);
    if (request.getOldPlanId().equals(request.getNewPlanId())) {
      throw new InvalidRequestException("New plan should not be the same with old plan");
    }

    val employer = employerService.findById(request.getEmployerId());

    val members = memberService.findAllMembersByEmployerId(employer.getId());

    val oldPlan = planService.findById(request.getOldPlanId());

    val newPlan = planService.findById(request.getNewPlanId());

    val planHistories = members.stream()
        .map(member -> {

          val planHistory = PlanHistory.of(oldPlan, member, null, request.getStartDate(), newPlan,
              request.getStartDate());

          if (LocalDate.now().isEqual(request.getStartDate())) {
            member.setPlan(newPlan);
            memberService.save(member);
          }
          return planHistory;
        }).toList();

    planHistoryRepository.saveAll(planHistories);
  }

  @Override
  public List<PlanHistory> findAllPlanHistoryStartToday() {
    return planHistoryRepository.findAllByStartDate(LocalDate.now());
  }
}
