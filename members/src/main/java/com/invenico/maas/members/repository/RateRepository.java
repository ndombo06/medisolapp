package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Rate;

import java.util.Optional;

public interface RateRepository extends BaseRepository<Rate> {
   Optional<Rate> findByIdAndPlanId(long rateId, long planId);
}
