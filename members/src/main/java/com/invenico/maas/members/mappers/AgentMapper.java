package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.AgentResponse;
import com.invenico.maas.members.model.Agent;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentMapper {
    AgentResponse map(Agent agent);
}
