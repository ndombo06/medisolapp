package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreatePlanSchemeRequest;
import com.invenico.maas.members.model.PlanScheme;

public interface PlanSchemeService extends ReadBaseService<PlanScheme> {
    PlanScheme createScheme(CreatePlanSchemeRequest request);

    PlanScheme updateScheme(CreatePlanSchemeRequest request);
}
