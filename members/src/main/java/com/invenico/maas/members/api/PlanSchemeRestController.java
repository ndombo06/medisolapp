package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreatePlaneSchemeRequest;
import com.invenico.maas.members.model.PlanScheme;
import com.invenico.maas.members.service.PlanSchemeService;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/plan-schemes")
public class PlanSchemeRestController {

    private final PlanSchemeService planSchemeService;

    public PlanSchemeRestController(PlanSchemeService planSchemeService) {
        this.planSchemeService = planSchemeService;
    }

    @PostMapping
    public PlanScheme createScheme(@RequestBody CreatePlaneSchemeRequest request) {
        return planSchemeService.createScheme(request);
    }

    @PutMapping("/{schemeId}")
    public PlanScheme updateScheme(@PathVariable long schemeId,
                                   @RequestBody CreatePlaneSchemeRequest request) {
        request.setId(schemeId);
        return planSchemeService.updateScheme(request);
    }

    @GetMapping("/{schemeId}")
    public PlanScheme getSchemeById(@PathVariable long schemeId) {
        return planSchemeService.findById(schemeId);
    }

    @GetMapping("/all")
    public Collection<PlanScheme> getAllPlanSchemes() {
        return planSchemeService.findAll();
    }

    @DeleteMapping("/{schemeId}")
    public GenericResponse deleteScheme(@PathVariable long schemeId) {
        planSchemeService.delete(schemeId);
        return new GenericResponse("Scheme successfully deleted");
    }

    @GetMapping("/{page}/{size}")
    public Page<PlanScheme> getAllPaginatedSchemes(@PathVariable int page,
                                                   @PathVariable int size) {
        return planSchemeService.findAll(PageRequest.of(page,size), null);
    }
}
