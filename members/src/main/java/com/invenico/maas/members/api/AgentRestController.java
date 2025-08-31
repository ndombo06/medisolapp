package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.ChangeAgentStatusRequest;
import com.invenico.maas.members.dto.request.CreateAgentRequest;
import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.service.AgentService;
import com.invenico.maas.usermanager.permissions.CanCreateAgent;
import com.invenico.maas.usermanager.permissions.CanReadAgent;
import com.invenico.maas.usermanager.permissions.CanUpdateAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/agents")
@RequiredArgsConstructor
public class AgentRestController {

    private final AgentService agentService;

    @PostMapping
    @CanCreateAgent
    @Audit(resource = "Agents", action = "Create New Agent", actionType = ActionType.CREATE)
    public AgentResponse createAgent(@RequestBody CreateAgentRequest request) {
        return agentService.createAgent(request);
    }

    @GetMapping("/{agentId}")
    @CanReadAgent
    public AgentResponse getAgentById(@PathVariable String agentId) {
        return agentService.findAgentById(agentId);
    }

    @GetMapping("/profile")
    public AgentResponse getAgentProfile() {
        return agentService.findAgentProfile();
    }

    @GetMapping("/{page}/{size}")
    @CanReadAgent
    public Page<AgentResponse> getAllAgents(@PathVariable int page, @PathVariable int size) {
        return agentService.findAllAgents(PageRequest.of(page, size));
    }

    @GetMapping("/service-providers/{serviceProviderId}/{page}/{size}")
    @CanReadAgent
    public Page<AgentResponse> getAllAgents(@PathVariable int page, @PathVariable int size,
                                            @PathVariable Long serviceProviderId) {
        return agentService.findAllAgentsByServiceProvider(serviceProviderId, PageRequest.of(page, size));
    }

    @PutMapping("/{agentId}/status")
    @CanUpdateAgent
    @Audit(resource = "Agents", action = "Change Agent Status", actionType = ActionType.UPDATE)
    public GenericResponse changeAgentStatus(@PathVariable String agentId,
                                             @RequestBody ChangeAgentStatusRequest request) {
        request.setAgentId(agentId);
        return agentService.changeAgentStatus(request);
    }
}
