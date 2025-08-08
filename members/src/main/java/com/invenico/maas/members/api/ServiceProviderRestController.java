package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.service.ServiceProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/v1/service-providers")
@RequiredArgsConstructor
public class ServiceProviderRestController {

    private final ServiceProviderService serviceProviderService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_CLINIC', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Clinics", action = "Create Clinic", actionType = ActionType.CREATE)
    public ServiceProvider createServiceProvider(@RequestBody CreateServiceProviderRequest request) {
        return serviceProviderService.createServiceProvider(request);
    }

    @PutMapping("/{serviceProviderId}")
    @PreAuthorize("hasAnyAuthority('UPDATE_CLINIC', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Clinic", action = "Update Clinic", actionType = ActionType.UPDATE)
    public ServiceProvider updateServiceProvider(@PathVariable long serviceProviderId,
                                                 @RequestBody CreateServiceProviderRequest request) {
        request.setId(serviceProviderId);
        return serviceProviderService.updateServiceProvider(request);
    }

    @GetMapping("/{serviceProviderId}")
    public ServiceProvider getServiceProviderById(@PathVariable long serviceProviderId) {
        return serviceProviderService.findById(serviceProviderId);
    }

    @DeleteMapping("/{serviceProviderId}")
    @PreAuthorize("hasAnyAuthority('DELETE_CLINIC', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Clinic", action = "Delete Clinic", actionType = ActionType.DELETE)
    public GenericResponse deleteServiceProvider(@PathVariable long serviceProviderId) {
        serviceProviderService.delete(serviceProviderId);
        return new GenericResponse("Service provider successfully deleted");
    }

    @GetMapping("/all")
    public Collection<ServiceProvider> getAllServiceProviders() {
        return serviceProviderService.findAll();
    }

    @GetMapping("/{page}/{size}")
    public Page<ServiceProvider> getPaginatedServiceProviders(@PathVariable int page,
                                                              @PathVariable int size,
                                                              @RequestParam(required = false) String searchQuery) {
        return serviceProviderService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }
}
