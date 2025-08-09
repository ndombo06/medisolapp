package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.request.PayMembershipPaymentReq;
import com.invenico.maas.billing.dto.response.BaseResponse;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.ValidateMembershipResponse;
import com.invenico.maas.billing.service.MembershipPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/memberships")
public class MembershipPaymentRestController {

    private final MembershipPaymentService membershipPaymentService;

    @GetMapping("/validate")
    public BaseResponse<ValidateMembershipResponse> validate(@RequestParam String memberNumber) {
        return membershipPaymentService.validate(memberNumber);
    }

    @PostMapping("/pay")
    public BaseResponse<PaymentProcessingResponse> pay(@RequestBody PayMembershipPaymentReq request) {
        return membershipPaymentService.pay(request);
    }

    @GetMapping("/payments/status")
    public BaseResponse<PaymentResponse> validateMembership(@RequestParam String transactionReference) {
        return membershipPaymentService.statusCheck(transactionReference);
    }
}
