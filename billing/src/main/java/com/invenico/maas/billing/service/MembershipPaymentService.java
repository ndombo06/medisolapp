package com.invenico.maas.billing.service;


import com.invenico.maas.billing.dto.request.PayMembershipPaymentReq;
import com.invenico.maas.billing.dto.response.BaseResponse;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.ValidateMembershipResponse;

public interface MembershipPaymentService {
    BaseResponse<ValidateMembershipResponse> validate(String memberNumber);

    BaseResponse<PaymentProcessingResponse> pay(PayMembershipPaymentReq request);

    BaseResponse<PaymentResponse> statusCheck(String transactionReference);
}
