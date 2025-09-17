package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.members.model.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PaymentGatewayRequestMapper {

    PaymentGatewayRequestMapper INSTANCE = Mappers.getMapper(PaymentGatewayRequestMapper.class);

    @Mapping(target = "orderReference", source = "payment.transactionReference")
    @Mapping(target = "amount", source = "payment.amount")
    @Mapping(target = "returnUrl", source = "paymentProperties.memberReturnUrl")
    @Mapping(target = "resultUrl", source = "paymentProperties.resultUrl")
    @Mapping(target = "itemName", expression = "java(invoice.getInvoiceNumber() + \":\" + invoice.getPeriodBilled())")
    @Mapping(target = "itemDescription", expression = "java(invoice.getInvoiceNumber() + \":\" + invoice.getPeriodBilled())")
    @Mapping(target = "currencyCode", source = "invoice.currency.code")
    @Mapping(target = "firstName", source = "member.firstName")
    @Mapping(target = "lastName", source = "member.surname")
    @Mapping(target = "mobilePhoneNumber", source = "member.mobileNumber")
    @Mapping(target = "email", source = "member.email")
    @Mapping(target = "paymentMobileNumber", ignore = true)
    PaymentGatewayRequest toRequest(Payment payment, Invoice invoice, Member member,
                                    PaymentProperties paymentProperties);

    @Mapping(target = "orderReference", source = "payment.transactionReference")
    @Mapping(target = "amount", source = "payment.amount")
    @Mapping(target = "returnUrl", source = "paymentProperties.memberReturnUrl")
    @Mapping(target = "resultUrl", source = "paymentProperties.resultUrl")
    @Mapping(target = "itemName", expression = "java(payment.getPaymentType().name())")
    @Mapping(target = "itemDescription", expression = "java(payment.getPaymentType().name())")
    @Mapping(target = "currencyCode", source = "payment.currency.code")
    @Mapping(target = "firstName", source = "member.firstName")
    @Mapping(target = "lastName", source = "member.surname")
    @Mapping(target = "mobilePhoneNumber", source = "member.mobileNumber")
    @Mapping(target = "email", source = "member.email")
    @Mapping(target = "paymentMobileNumber", ignore = true)
    PaymentGatewayRequest toRequest(Payment payment, Member member,
                                    PaymentProperties paymentProperties);
}
