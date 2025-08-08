package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.ClinicVisitRequest;
import com.invenico.maas.members.dto.response.ClinicVisitResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface ClinicVisitService {
    ClinicVisitResponse createVisit(ClinicVisitRequest request);

    Page<ClinicVisitResponse> findVisitsByMemberId(Long memberId, PageRequest pageRequest);

    ClinicVisitResponse findVisitById(String clinicVisitId);

   Page<ClinicVisitResponse> findMemberProfileVisits(int page, int size);

    Page<ClinicVisitResponse> findServiceProviderProfileVisits(int page, int size, String memberNumber);

    Page<ClinicVisitResponse> findAllVisits(String memberNumber, PageRequest pageRequest);
}