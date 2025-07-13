package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.AgentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeAgentStatusRequest {

    @JsonIgnore
    private String agentId;

    @NotBlank(message = "Status is required")
    private String reason;

    @NotNull(message = "Status is required")
    private AgentStatus agentStatus;
}
