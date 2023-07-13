package com.invenico.maas.members.impl;

import static java.util.Objects.isNull;

import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.PlanHistory;
import com.invenico.maas.members.repository.PlanHistoryRepository;
import com.invenico.maas.members.service.PlanHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class PlanHistoryServiceImpl extends ReadBaseServiceImpl<PlanHistory> implements PlanHistoryService {

  private final PlanHistoryRepository planHistoryRepository;

  public PlanHistoryServiceImpl(PlanHistoryRepository planHistoryRepository) {
    super(planHistoryRepository);
    this.planHistoryRepository = planHistoryRepository;
  }

  @Override
  public Page<PlanHistory> findAllByMemberId(Long memberId, PageRequest pageRequest,
      String searchQuery) {
    Specification<PlanHistory> memberSpec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("member").get("id"), memberId);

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
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("dependent").get("id"), dependentId);

    if (isNull(searchQuery)) {
      return this.planHistoryRepository.findAll(dependentSpec, pageRequest);
    } else {
      Specification<PlanHistory> spec = (new CustomSpecificationTemplateImplBuilder<PlanHistory>())
          .buildSpecification(searchQuery)
          .and(dependentSpec);
      return this.planHistoryRepository.findAll(spec, pageRequest);
    }
  }
}
