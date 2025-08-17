package com.invenico.maas.members.impl;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.ServiceProviderRepository;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Slf4j
@Service
public class ServiceProviderServiceImpl extends ReadBaseServiceImpl<ServiceProvider> implements
        ServiceProviderService {

    private final ServiceProviderRepository serviceProviderRepository;

    private final UserService userService;

    private final GroupService groupService;

    public ServiceProviderServiceImpl(ServiceProviderRepository serviceProviderRepository,
                                      UserService userService, GroupService groupService) {
        super(serviceProviderRepository);
        this.serviceProviderRepository = serviceProviderRepository;
        this.userService = userService;
        this.groupService = groupService;
    }

    @Override
    @Transactional
    public ServiceProvider createServiceProvider(CreateServiceProviderRequest request) {
        validate(request);

        ServiceProvider serviceProvider = mapToEntity(request, ServiceProvider.class);
        serviceProvider.setAdminUser(null);
        serviceProvider.setStatus(AgentStatus.ACTIVE);

        val adminUserRequest = request.getAdminUser();
        if (adminUserRequest != null) {
            validateAdminUserRequest(adminUserRequest);

            serviceProvider = serviceProviderRepository.save(serviceProvider);
            adminUserRequest.setServiceProviderId(serviceProvider.getId());

            final Group group = groupService.findByName(SystemGroups.SERVICE_PROVIDER.name());

            final String password = PasswordGenerator.generatePassword(6);
            adminUserRequest.setGroup(group);
            adminUserRequest.setPassword(password);
            adminUserRequest.setConfirmPassword(password);
            adminUserRequest.setPasswordGenerated(true);

            final User adminUser = userService.createClientUser(adminUserRequest);
            serviceProvider.setAdminUser(adminUser);
        }

        return serviceProviderRepository.save(serviceProvider);
    }


    @Override
    public ServiceProvider updateServiceProvider(CreateServiceProviderRequest request) {
        validate(request);

        val serviceProvider = findById(request.getId());

        updateEntity(serviceProvider, request);
        return serviceProviderRepository.save(serviceProvider);
    }

    private void validateAdminUserRequest(CreateClientUserRequest request) {
        validate(request);

        String username = request.getUsername().trim();
        if (StringUtils.containsWhitespace(username)) {
            throw new InvalidRequestException("Username must not contain whitespaces.");
        }

        if (userService.existsByUsername(username)) {
            throw new InvalidRequestException("Username already in use.");
        }

        if (userService.existsByEmail(request.getEmail())) {
            throw new InvalidRequestException("Email address already in use.");
        }
    }

}
