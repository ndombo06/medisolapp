package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateEmployerRequest;
import com.invenico.maas.members.dto.request.UpdateEmployerRequest;
import com.invenico.maas.members.model.Employer;

public interface EmployerService extends ReadBaseService<Employer> {
    Employer registerEmployer(CreateEmployerRequest request);

    Employer updateEmployer(UpdateEmployerRequest request);

    void save(Employer employer);
}
