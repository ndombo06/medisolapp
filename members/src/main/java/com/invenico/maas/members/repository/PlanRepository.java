package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.PlanType;
import com.invenico.maas.members.model.Plan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PlanRepository extends BaseRepository<Plan> {
    Page<Plan> findAllByCurrency(Currency currency, Pageable pageRequest);

    boolean existsByNameAndCurrency(PlanType name, Currency currency);
}
