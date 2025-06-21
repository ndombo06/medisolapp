package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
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
@RequestMapping("/v1/service-providers")
public class ServiceProviderRestController {

    private final ServiceProviderService serviceProviderService;

    public ServiceProviderRestController(ServiceProviderService serviceProviderService) {
        this.serviceProviderService = serviceProviderService;
    }

    @PostMapping
    public ServiceProvider createServiceProvider(@RequestBody CreateServiceProviderRequest request) {
        return serviceProviderService.createServiceProvider(request);
    }

    @PutMapping("/{serviceProviderId}")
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

    @PutMapping("/{serviceProviderId}/user")
    public ServiceProvider updateAdminUser(@PathVariable long serviceProviderId,
                                           @RequestBody CreateClientUserRequest command) {
        command.setServiceProviderId(serviceProviderId);
        return serviceProviderService.updateAdminUser(command);
    }
}
