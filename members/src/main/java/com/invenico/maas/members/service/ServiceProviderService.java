package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;

public interface ServiceProviderService extends ReadBaseService<ServiceProvider> {

    ServiceProvider createServiceProvider(CreateServiceProviderRequest request);

    ServiceProvider updateServiceProvider(CreateServiceProviderRequest request);
}
