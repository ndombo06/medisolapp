package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.ApproveSmeRequest;
import com.invenico.maas.members.dto.request.SmeRequestDto;
import com.invenico.maas.members.dto.request.UpgradeMemberToSmeRequest;
import com.invenico.maas.members.dto.response.SmeResponse;
import com.invenico.maas.members.enums.SmeStatus;
import com.invenico.maas.members.model.SmeMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SmeService {
    SmeResponse registerSme(SmeRequestDto request);
    SmeResponse approveSme(ApproveSmeRequest request);
    SmeResponse getSmeById(String id);
    Page<SmeResponse> getAllSmes(Pageable pageable, String search);
 
    void updateSmeStatus(String id, SmeStatus smeStatus);

    SmeResponse upgradeToSme(UpgradeMemberToSmeRequest request);

    SmeMember findByMemberId(Long memberId);

    SmeStatus findSmeStatus(String username);

    void updateSubscription(String id, String periodBilled);
}
