package com.invenico.maas.members.impl;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.dto.request.ChangeAgentStatusRequest;
import com.invenico.maas.members.dto.request.CreateAgentRequest;
import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.mappers.AgentMapper;
import com.invenico.maas.members.model.Agent;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.AgentRepository;
import com.invenico.maas.members.service.AgentService;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;

    private final UserService userService;

    private final GroupService groupService;

    private final ServiceProviderService serviceProviderService;

    private final AgentMapper agentMapper;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    @Override
    @Transactional
    public AgentResponse createAgent(final CreateAgentRequest request) {
        validate(request);

        final Agent agent = new Agent();
        agent.setId(UUID.randomUUID().toString());
        if (request.getServiceProviderId() != null) {
            final ServiceProvider serviceProvider =
                    serviceProviderService.findById(request.getServiceProviderId());
            agent.setServiceProvider(serviceProvider);
        }
        final Group group = groupService.findByName(SystemGroups.AGENT.name());

        final CreateClientUserRequest createClientUserRequest = getCreateClientUserRequest(request, group);

        val user = userService.createClientUser(createClientUserRequest);

        agent.setUser(user);
        agent.setStatus(AgentStatus.ACTIVE);
        agent.setMobileNumber(request.getMobileNumber());

        final Agent savedAgent = agentRepository.save(agent);

        return agentMapper.map(savedAgent);

    }

    @Override
    public AgentResponse findAgentById(final String agentId) {
        final Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new RecordNotFoundException("Agent not found"));

        return agentMapper.map(agent);
    }

    @Override
    public Page<AgentResponse> findAllAgents(final PageRequest pageRequest) {
        return agentRepository.findAll(pageRequest).map(agentMapper::map);
    }

    @Override
    public Page<AgentResponse> findAllAgentsByServiceProvider(final Long serviceProviderId,
                                                              final PageRequest pageRequest) {
        return agentRepository.findAllByServiceProviderId(serviceProviderId, pageRequest)
                .map(agentMapper::map);
    }

    @Override
    public GenericResponse changeAgentStatus(final ChangeAgentStatusRequest request) {
        final Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new RecordNotFoundException("Agent not found"));

        agent.setStatus(request.getAgentStatus());
        agent.setReason(request.getReason());
        agentRepository.save(agent);
        return new GenericResponse("Agent status successfully changed");
    }

    @Override
    public AgentResponse findAgentProfile() {
        final String username = authenticatedUserUtil.getUsername();

        return agentRepository.findByUserUsername(username).map(agentMapper::map)
                .orElseThrow(() -> new RecordNotFoundException("Agent profile not found"));
    }

    @Override
    public Agent findById(String agentId) {
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new RecordNotFoundException("Agent not found"));
    }

    private CreateClientUserRequest getCreateClientUserRequest(final CreateAgentRequest request,
                                                               final Group group) {
        final String password = PasswordGenerator.generatePassword(6);
        final CreateClientUserRequest createClientUserRequest = new CreateClientUserRequest();
        createClientUserRequest.setUsername(StringUtils.isBlank(request.getEmail()) ? request.getMobileNumber() : request.getEmail());
        createClientUserRequest.setPassword(password);
        createClientUserRequest.setEmail(request.getEmail());
        createClientUserRequest.setPasswordGenerated(true);
        createClientUserRequest.setConfirmPassword(password);
        createClientUserRequest.setGroup(group);
        createClientUserRequest.setName(request.getFirstName());
        createClientUserRequest.setLastName(request.getLastName());
        return createClientUserRequest;
    }
}
