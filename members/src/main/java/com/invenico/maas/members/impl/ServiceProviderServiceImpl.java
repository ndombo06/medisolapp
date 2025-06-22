package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static java.util.Objects.nonNull;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateServiceProviderRequest;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.ServiceProviderRepository;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.dto.NewUserCommand;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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

        serviceProvider = serviceProviderRepository.save(serviceProvider);
        if (nonNull(request.getAdminUser())) {
            validate(request.getAdminUser());

            if (userService.existsByUsername(request.getAdminUser().getUsername())) {
                throw new InvalidRequestException("Username already in use");
            }

            if (StringUtils.containsWhitespace(request.getAdminUser().getUsername().trim()))
                throw new InvalidRequestException("Username must not contain any whitespaces");

            val adminUser = request.getAdminUser();

            adminUser.setServiceProviderId(serviceProvider.getId());

            val group = groupService.findByName(SystemGroups.SERVICE_PROVIDER.name());

            final String password = PasswordGenerator.generatePassword(6);
            adminUser.setGroup(group);
            adminUser.setPassword(password);
            adminUser.setConfirmPassword(password);
            adminUser.setPasswordGenerated(true);
            val user = userService.createClientUser(adminUser);
            serviceProvider.setAdminUser(user);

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

    @Override
    public ServiceProvider updateAdminUser(CreateClientUserRequest command) {
        validate(command);

        val serviceProvider = findById(command.getServiceProviderId());

        Optional<User> optionalUser = Optional.ofNullable(serviceProvider.getAdminUser());

        val group = groupService.findByName(SystemGroups.SERVICE_PROVIDER.name());

        if (optionalUser.isPresent()) {
            NewUserCommand newUserCommand = new NewUserCommand();
            newUserCommand.setUserId(optionalUser.get().getId());
            newUserCommand.setEmail(command.getEmail());
            newUserCommand.setFirstName(command.getName());
            newUserCommand.setGroupId(group.getId());
            newUserCommand.setUsername(command.getUsername());
            userService.update(newUserCommand);
        } else {

            command.setServiceProviderId(serviceProvider.getId());

            command.setGroup(group);
            val user = userService.createClientUser(command);
            serviceProvider.setAdminUser(user);
        }

        return serviceProviderRepository.save(serviceProvider);
    }
}
