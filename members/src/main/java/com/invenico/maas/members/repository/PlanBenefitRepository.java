package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.PlanBenefit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PlanBenefitRepository extends BaseRepository<PlanBenefit> {
    Optional<PlanBenefit> findByIdPlanIdAndIdBenefitId(long planId, long benefitId);

    void deleteByIdPlanIdAndIdBenefitId(long planId, long benefitId);

    Page<PlanBenefit> findAllByIdPlanId(long planId, Pageable pageRequest);

    List<Benefit> findAllByIdPlanId(Long id);
}
