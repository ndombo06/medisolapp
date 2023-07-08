package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreatePlaneSchemeRequest;
import com.invenico.maas.members.model.PlanScheme;

public interface PlanSchemeService extends ReadBaseService<PlanScheme> {
    PlanScheme createScheme(CreatePlaneSchemeRequest request);

    PlanScheme updateScheme(CreatePlaneSchemeRequest request);
}
