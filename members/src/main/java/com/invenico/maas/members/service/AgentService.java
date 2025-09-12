package com.invenico.maas.members.service;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.ChangeAgentStatusRequest;
import com.invenico.maas.members.dto.request.CreateAgentRequest;
import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface AgentService {
    AgentResponse createAgent(CreateAgentRequest request);

    AgentResponse findAgentById(String agentId);

    Page<AgentResponse> findAllAgents(PageRequest pageRequest);

    Page<AgentResponse> findAllAgentsByServiceProvider(Long serviceProviderId, PageRequest of);

    GenericResponse changeAgentStatus(ChangeAgentStatusRequest request);

    AgentResponse findAgentProfile();

    Agent findById(String agentId);
}
