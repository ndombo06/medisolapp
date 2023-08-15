package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.PlanBenefit;

import java.util.Optional;

public interface PlanBenefitRepository extends BaseRepository<PlanBenefit> {
    Optional<PlanBenefit> findByIdPlanIdAndIdBenefitId(long planId, long benefitId);

    void deleteByIdPlanIdAndIdBenefitId(long planId, long benefitId);
}
