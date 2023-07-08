package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Benefit;

import java.util.Optional;

public interface BenefitRepository extends BaseRepository<Benefit> {
    Optional<Benefit> findByIdAndPlanId(long benefitId, long planId);
}
