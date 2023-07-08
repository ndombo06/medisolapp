package com.invenico.maas.members.api;

import com.invenico.maas.members.model.Individual;
import com.invenico.maas.members.service.IndividualGroupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/individuals/members")
public class IndividualGroupRestController {

    private final IndividualGroupService individualGroupService;

    public IndividualGroupRestController(IndividualGroupService individualGroupService) {
        this.individualGroupService = individualGroupService;
    }

    @GetMapping("/{page}/{size}")
    public Page<Individual> getPaginatedIndividualMembers(@PathVariable int page,
                                                          @PathVariable int size,
                                                          @RequestParam(required = false) String searchQuery) {
        return individualGroupService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @GetMapping("/{individualId}")
    public Individual getIndividualMemberById(@PathVariable long individualId) {
        return individualGroupService.findById(individualId);
    }
}
