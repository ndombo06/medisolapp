package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PaymentMapper {
    @Mapping(source = "payment.member.surname", target = "member.lastName")
    PaymentResponse map(Payment payment);
}
