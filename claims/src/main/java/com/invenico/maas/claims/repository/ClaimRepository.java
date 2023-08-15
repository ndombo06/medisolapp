package com.invenico.maas.claims.repository;

import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClaimRepository extends BaseRepository<Claim> {
    Page<Claim> findAllByMemberId(long memberId, Pageable pageRequest);

    Page<Claim> findAllByDependentId(long dependentId, Pageable pageRequest);

    Page<Claim> findAllByServiceProviderId(long serviceProviderId, Pageable pageRequest);
}
