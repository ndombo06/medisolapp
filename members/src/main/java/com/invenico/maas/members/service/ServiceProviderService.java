package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;

public interface ServiceProviderService extends ReadBaseService<ServiceProvider> {

  ServiceProvider createServiceProvider(CreateServiceProviderRequest request);

  ServiceProvider updateServiceProvider(CreateServiceProviderRequest request);

  ServiceProvider updateAdminUser(CreateClientUserRequest command);
}
