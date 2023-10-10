package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreatePlaneSchemeRequest;
import com.invenico.maas.members.model.PlanScheme;
import com.invenico.maas.members.repository.PlanSchemeRepository;
import com.invenico.maas.members.service.PlanSchemeService;
import lombok.val;
import org.springframework.stereotype.Service;

@Service
public class PlanSchemeServiceImpl extends ReadBaseServiceImpl<PlanScheme> implements PlanSchemeService {

    private final PlanSchemeRepository planSchemeRepository;

    public PlanSchemeServiceImpl(PlanSchemeRepository planSchemeRepository) {
        super(planSchemeRepository);
        this.planSchemeRepository = planSchemeRepository;
    }

    @Override
    public PlanScheme createScheme(CreatePlaneSchemeRequest request) {
        validate(request);

        val planScheme = mapToEntity(request, PlanScheme.class);
        return planSchemeRepository.save(planScheme);
    }

    @Override
    public PlanScheme updateScheme(CreatePlaneSchemeRequest request) {
        validate(request);

        val planScheme = findById(request.getId());
        updateEntity(planScheme, request);
        return planSchemeRepository.save(planScheme);
    }
}
