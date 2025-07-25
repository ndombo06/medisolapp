package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.dto.request.MakeInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeVendorInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeVendorRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/v1/payments")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/vendor/invoice")
    @Audit(resource = "Payments", action = "Pay Vendor Invoice", actionType = ActionType.CREATE)
    public PaymentProcessingResponse payVendorInvoice(@RequestBody MakeVendorInvoicePaymentRequest request) {
        return paymentService.payVendorInvoice(request);
    }

    @PostMapping("/member/invoice")
    @Audit(resource = "Payments", action = "Pay Member Invoice", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeInvoicePayment(@RequestBody MakeInvoicePaymentRequest request) {
        return paymentService.makeInvoicePayment(request);
    }

    @PostMapping("/vendor/{vendorId}/registration-fee")
    @PreAuthorize("hasAnyAuthority('VENDOR', 'MEMBER')")
    @Audit(resource = "Payments", action = "Pay Vendor Registration Fee", actionType = ActionType.CREATE)
    public PaymentProcessingResponse makeRegistrationPayment(@PathVariable String vendorId,
                                                             @RequestBody MakeVendorRegistrationPaymentRequest request) {
        request.setVendorId(vendorId);
        return paymentService.makeRegistrationPayment(request);
    }

    @GetMapping("/invoices/{invoiceId}/{page}/{size}")
    public Page<PaymentResponse> getPaymentsByInvoice(@PathVariable Long invoiceId,
                                                      @PathVariable int page,
                                                      @PathVariable int size) {
        return paymentService.findAllPaymentsByInvoiceId(invoiceId, PageRequest.of(page, size));
    }

    @GetMapping("/member/{memberId}/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_PAYMENTS', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER', 'AGENT')")
    public Page<PaymentResponse> getPaymentsByMember(@PathVariable Long memberId,
                                                     @PathVariable int page,
                                                     @PathVariable int size) {
        return paymentService.findAllPaymentByMemberId(memberId, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_PAYMENTS', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    public Page<PaymentResponse> getAllPayments(@PathVariable int page,
                                                @PathVariable int size) {
        return paymentService.findAllPayments(PageRequest.of(page, size));
    }

    @GetMapping("/member-profile/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('MEMBER', 'VENDOR')")
    public Page<PaymentResponse> getAllMemberPayments(@PathVariable int page,
                                                      @PathVariable int size) {
        return paymentService.findAllMemberPayments(PageRequest.of(page, size));
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getPaymentById(@PathVariable long paymentId) {
        return paymentService.findById(paymentId);
    }

    @GetMapping("/service-provider/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER')")
    public ResponseEntity<Page<PaymentResponse>> getServiceProviderPayments(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(paymentService.findServiceProviderPayments(page, size, memberNumber));
    }

    @PostMapping("/webhook")
    @Audit(resource = "Payments", action = "Receive Payment Response", actionType = ActionType.UPDATE)
    public void receiveWebhook(@RequestBody PaymentStatusResponse response) {
        log.info("--> Webhook received: {}", response);
        try {
            paymentService.processPaymentResponse(response);
        } catch (final Exception e) {
            log.error("---> Webhook processing failed {}", e.getMessage());
        }
    }

}
