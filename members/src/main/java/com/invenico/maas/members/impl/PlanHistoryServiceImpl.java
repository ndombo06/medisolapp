package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.PlanHistory;
import com.invenico.maas.members.repository.PlanHistoryRepository;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanHistoryService;
import com.invenico.maas.members.service.PlanService;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.isNull;

@Service
@Transactional
public class PlanHistoryServiceImpl extends ReadBaseServiceImpl<PlanHistory> implements
        PlanHistoryService {

    private final PlanHistoryRepository planHistoryRepository;

    private final MemberService memberService;

    private final PlanService planService;

    public PlanHistoryServiceImpl(PlanHistoryRepository planHistoryRepository,
                                  MemberService memberService, PlanService planService) {
        super(planHistoryRepository);
        this.planHistoryRepository = planHistoryRepository;
        this.memberService = memberService;
        this.planService = planService;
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
    public PlanHistory changeMemberPlan(ChangePrincipalMemberPlanRequest request) {
        validate(request);

        if (request.getOldPlanId().equals(request.getNewPlanId())) {
            throw new InvalidRequestException("New plan should not be the same with old plan");
        }

        val member = memberService.findMemberByMemberNumber(request.getMemberNumber());

        val oldPlan = planService.findById(request.getOldPlanId());

        val newPlan = planService.findById(request.getNewPlanId());

        val planHistory = PlanHistory.of(oldPlan, member, request.getStartDate(), newPlan,
                request.getStartDate());

        if (LocalDate.now().isEqual(request.getStartDate())) {
            member.setPlan(newPlan);
            memberService.save(member);
        }

        return planHistoryRepository.save(planHistory);
    }

    @Override
    public List<PlanHistory> findAllPlanHistoryStartToday() {
        return planHistoryRepository.findAllByStartDate(LocalDate.now());
    }
}
