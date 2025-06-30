package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.PlanBenefit;
import java.util.List;
import java.util.Optional;

import com.invenico.maas.members.model.PlanBenefitId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PlanBenefitRepository extends BaseRepository<PlanBenefit> {
    Optional<PlanBenefit> findByIdPlanIdAndIdBenefitId(long planId, long benefitId);

    void deleteByIdPlanIdAndIdBenefitId(long planId, long benefitId);

    Page<PlanBenefit> findAllByIdPlanId(long planId, Pageable pageRequest);

    List<PlanBenefit> findAllByIdPlanId(Long id);

    boolean existsById(PlanBenefitId id);
}
