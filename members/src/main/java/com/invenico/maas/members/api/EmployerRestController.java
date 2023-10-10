package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateEmployerRequest;
import com.invenico.maas.members.dto.request.UpdateEmployerRequest;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.service.EmployerService;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/employers")
public class EmployerRestController {

    private final EmployerService employerService;

    public EmployerRestController(EmployerService employerService) {
        this.employerService = employerService;
    }

    @PostMapping
    public Employer registerEmployer(@RequestBody CreateEmployerRequest request) {
        return employerService.registerEmployer(request);
    }

    @PutMapping("/{employerId}")
    public Employer updateEmployer(@PathVariable long employerId,
                                   @RequestBody UpdateEmployerRequest request) {
        request.setEmployerId(employerId);
        return employerService.updateEmployer(request);
    }

    @GetMapping("/{employerId}")
    public Employer getEmployerById(@PathVariable long employerId) {
        return employerService.findById(employerId);
    }

    @GetMapping("/all")
    public Collection<Employer> getAllEmployers() {
        return employerService.findAll();
    }

    @GetMapping("/{page}/{size}")
    public Page<Employer> getPaginatedEmployers(@PathVariable int page,
                                                @PathVariable int size,
                                                @RequestParam(required = false) String searchQuery) {
        return employerService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @DeleteMapping("/{employerId}")
    public GenericResponse deleteEmployer(@PathVariable long employerId) {
        employerService.delete(employerId);
        return new GenericResponse("Employer successfully deleted");
    }

}
