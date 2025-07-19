package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.ChangeAgentStatusRequest;
import com.invenico.maas.members.dto.request.CreateAgentRequest;
import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.service.AgentService;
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
    @Audit(resource = "Agents", action = "Create New Agent", actionType = ActionType.CREATE)
    public AgentResponse createAgent(@RequestBody CreateAgentRequest request) {
        return agentService.createAgent(request);
    }

    @GetMapping("/{agentId}")
    public AgentResponse getAgentById(@PathVariable String agentId) {
        return agentService.findAgentById(agentId);
    }

    @GetMapping("/{page}/{size}")
    public Page<AgentResponse> getAllAgents(@PathVariable int page, @PathVariable int size) {
        return agentService.findAllAgents(PageRequest.of(page, size));
    }

    @GetMapping("/service-providers/{serviceProviderId}/{page}/{size}")
    public Page<AgentResponse> getAllAgents(@PathVariable int page, @PathVariable int size,
                                            @PathVariable Long serviceProviderId) {
        return agentService.findAllAgentsByServiceProvider(serviceProviderId, PageRequest.of(page, size));
    }

    @PutMapping("/{agentId}/status")
    @Audit(resource = "Agents", action = "Change Agent Status", actionType = ActionType.UPDATE)
    public GenericResponse changeAgentStatus(@PathVariable String agentId,
                                             @RequestBody ChangeAgentStatusRequest request) {
        request.setAgentId(agentId);
        return agentService.changeAgentStatus(request);
    }
}
