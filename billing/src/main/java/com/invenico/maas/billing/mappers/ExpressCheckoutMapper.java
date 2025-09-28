package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.clients.*;
import com.invenico.maas.billing.dto.request.ConfirmExpressPaymentRequest;
import com.invenico.maas.billing.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ExpressCheckoutMapper {

    @Mapping(target = "mobilePhoneNumber", source = "paymentMobileNumber")
    InnbucksCheckoutRequest toInnBucksRequest(PaymentGatewayRequest request);

    @Mapping(target = "zbWalletMobile", source = "paymentMobileNumber")
    SmileCashCheckoutRequest toSmileCashRequest(PaymentGatewayRequest request);

    @Mapping(target = "omariMobile", source = "paymentMobileNumber")
    OmariCheckoutRequest toOmariRequest(PaymentGatewayRequest request);

    @Mapping(target = "ecocashMobile", source = "paymentMobileNumber")
    EcocashCheckoutRequest toEcocashRequest(PaymentGatewayRequest request);

    @Mapping(target = "transactionReference", source = "payment.gatewayTransactionReference")
    @Mapping(target = "omariMobile", source = "request.paymentMobileNumber")
    OmariConfirmPaymentRequest  toConfirmOmari(ConfirmExpressPaymentRequest request, Payment payment);

    @Mapping(target = "transactionReference", source = "payment.gatewayTransactionReference")
    SmileCashConfirmPaymentRequest  toConfirmSmileCash(ConfirmExpressPaymentRequest request, Payment payment);
}
