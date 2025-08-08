package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.model.Address;
import lombok.Data;

@Data
public class AgentResponse {

    private String id;

    private UserSummary user;

    private ServiceProviderSummary serviceProvider;

    private AgentStatus status;

    private Address address;
}
