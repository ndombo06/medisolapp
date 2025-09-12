package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.dto.response.PayoutTransactionResponse;
import com.invenico.maas.billing.model.PayoutTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PayoutTransactionMapper {

    @Mapping(target = "agentFirstName", source = "payoutTransaction.agent.user.firstName")
    @Mapping(target = "agentLastName", source = "payoutTransaction.agent.user.lastName")
    PayoutTransactionResponse map(PayoutTransaction payoutTransaction);
}
