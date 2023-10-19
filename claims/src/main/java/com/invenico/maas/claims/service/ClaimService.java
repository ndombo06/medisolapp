package com.invenico.maas.claims.service;

import com.invenico.maas.claims.dto.request.CalculateTariffRewardRequest;
import com.invenico.maas.members.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimProcessResult;
import com.invenico.maas.commons.service.ReadBaseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface ClaimService extends ReadBaseService<Claim> {
    Claim createClaim(CreateClaimRequest request);

    Page<Claim> findAllClaimsByServiceProviderId(long serviceProviderId, PageRequest pageRequest);

    Page<Claim> findAllClaimsByDependentId(long dependentId, PageRequest pageRequest);

    Page<Claim> findAllClaimsByMemberId(long memberId, PageRequest pageRequest);

    ClaimProcessResult calculate(CalculateTariffRewardRequest request);
}
