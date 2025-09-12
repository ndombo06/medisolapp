package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.dto.request.PayInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.dto.response.RegistrationFeeResponse;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.usermanager.permissions.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/payments")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/member/invoice")
    @Audit(resource = "Payments", action = "Pay Member Invoice", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeInvoicePayment(@RequestBody PayInvoicePaymentRequest request) {
        return paymentService.makeInvoicePayment(request);
    }

    @PostMapping("/vendor/registration-fee")
    @CanMakeRegistrationPayment
    @Audit(resource = "Payments", action = "Pay Registration Fee", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeSmeRegistrationPayment(
            @RequestBody MakeRegistrationPaymentRequest request) {
        return paymentService.makeSmeRegistrationPayment(request);
    }

    @PostMapping("/member/registration-fee")
    @CanMakeRegistrationPayment
    @Audit(resource = "Payments", action = "Pay Registration Fee", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeMemberRegistrationPayment(
            @RequestBody MakeRegistrationPaymentRequest request) {
        return paymentService.makeMemberRegistrationPayment(request);
    }

    @PostMapping("/registration-fee")
    @CanMakeRegistrationPayment
    @Audit(resource = "Payments", action = "Pay Registration Fee", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeRegistrationPayment(
            @RequestBody PayRegistrationPaymentRequest request) {
        return paymentService.makeRegistrationPayment(request);
    }

    @GetMapping("/invoices/{invoiceId}/{page}/{size}")
    @CanReadInvoice
    public Page<PaymentResponse> getPaymentsByInvoice(@PathVariable Long invoiceId,
                                                      @PathVariable int page,
                                                      @PathVariable int size) {
        return paymentService.findAllPaymentsByInvoiceId(invoiceId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")));
    }

    @GetMapping("/member/{memberId}/{page}/{size}")
    @CanReadPayment
    public Page<PaymentResponse> getPaymentsByMember(@PathVariable Long memberId,
                                                     @PathVariable int page,
                                                     @PathVariable int size) {
        return paymentService.findAllPaymentByMemberId(memberId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")));
    }

    @GetMapping("/{page}/{size}")
    @CanReadPayment
    public Page<PaymentResponse> getAllPayments(@PathVariable int page,
                                                @PathVariable int size) {
        return paymentService.findAllPayments(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")));
    }

    @GetMapping("/member-profile/{page}/{size}")
    @CanReadMemberProfile
    public Page<PaymentResponse> getAllMemberPayments(@PathVariable int page,
                                                      @PathVariable int size) {
        return paymentService.findAllMemberPayments(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")));
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getPaymentById(@PathVariable long paymentId) {
        return paymentService.findById(paymentId);
    }

    @GetMapping("/service-provider/{page}/{size}")
    @CanReadServiceProviderPayments
    public ResponseEntity<Page<PaymentResponse>> getServiceProviderPayments(
            @PathVariable int page, @PathVariable int size,
            @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(paymentService.findServiceProviderPayments(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")), memberNumber));
    }

    @PostMapping("/webhook")
    @Audit(resource = "Payments", action = "Receive Payment Response", actionType = ActionType.UPDATE)
    public void receiveWebhook(@RequestBody PaymentStatusResponse response) {
        log.info("--> Webhook received: {}", response);
        try {
            paymentService.processPaymentResponse(response, response.getOrderReference());
        } catch (final Exception e) {
            log.error("---> Webhook processing failed {}", e.getMessage());
        }
    }

    @GetMapping("/registration-fee")
    public List<RegistrationFeeResponse> getRegistrationFee() {
        return paymentService.findRegistrationFee();
    }

    @GetMapping("/agents/{page}/{size}")
    @CanReadAgentPayments
    public ResponseEntity<Page<PaymentResponse>> getAgentsPayments(
            @PathVariable int page, @PathVariable int size) {
        return ResponseEntity.ok(paymentService.findAgentPayments(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"))));
    }

    @GetMapping("/payouts/{payoutId}/{page}/{size}")
    public Page<PaymentResponse> getPaymentsByPayoutId(@PathVariable Long payoutId, @PathVariable int page,
                                                       @PathVariable int size) {
        return paymentService.findPaymentsByPayoutId(payoutId, PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")));
    }
}
