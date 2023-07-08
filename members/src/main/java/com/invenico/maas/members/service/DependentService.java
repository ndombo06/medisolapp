package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateDependentRequest;
import com.invenico.maas.members.model.Dependent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface DependentService extends ReadBaseService<Dependent> {
    Dependent createDependent(CreateDependentRequest request);

    Dependent updateDependent(CreateDependentRequest request);

    Page<Dependent> findAllDependentsByMemberId(PageRequest pageRequest, long memberId, String searchQuery);
}
