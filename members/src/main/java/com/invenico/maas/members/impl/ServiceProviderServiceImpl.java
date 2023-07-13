package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.ServiceProviderRepository;
import com.invenico.maas.members.service.ServiceProviderService;
import lombok.val;
import org.springframework.stereotype.Service;

@Service
public class ServiceProviderServiceImpl extends ReadBaseServiceImpl<ServiceProvider> implements
    ServiceProviderService {

  private final ServiceProviderRepository serviceProviderRepository;

  public ServiceProviderServiceImpl(ServiceProviderRepository serviceProviderRepository) {
    super(serviceProviderRepository);
    this.serviceProviderRepository = serviceProviderRepository;
  }

  @Override
  public ServiceProvider createServiceProvider(CreateServiceProviderRequest request) {
    validate(request);

    val serviceProvider = mapToEntity(request, ServiceProvider.class);

    return serviceProviderRepository.save(serviceProvider);
  }

  @Override
  public ServiceProvider updateServiceProvider(CreateServiceProviderRequest request) {
    validate(request);

    val serviceProvider = findById(request.getId());

    updateEntity(serviceProvider, request);
    return serviceProviderRepository.save(serviceProvider);
  }
}
